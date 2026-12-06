package com.aikostar.companion.client.screen;

import com.aikostar.companion.client.config.CredentialsFile;
import com.aikostar.companion.client.config.KeyCheck;
import com.aikostar.companion.client.config.SettingsFile;
import com.aikostar.companion.credentials.CompanionCredentials;
import com.aikostar.companion.credentials.CompanionSettings;
import com.aikostar.companion.network.CredentialsPacket;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.personality.Personality;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * The first thing a new install shows: pick a language, and decide what the companion runs on.
 *
 * <p>It comes up over the main menu on the first launch and never again on its own, which is the
 * only reason it can afford to be a wall in front of the game — the two questions it asks are the
 * two that are painful to discover later. The AI half is deliberately answerable in two ways: a key
 * that tests good, or an explicit "play without AI". Start stays dark until one of them lands, so
 * nobody walks away from this screen with a half-configured mod believing it is set up.
 *
 * <p>An {@link KeyCheck.Status#OFFLINE OFFLINE} verdict opens Start too. Being on a plane is not a
 * reason to be held on a screen; only a key the service actively refused keeps the button dark.
 */
public class CompanionWelcomeScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PADDING = 10;
    private static final int FIELD_WIDTH = PANEL_WIDTH - 2 * PADDING;
    private static final int WIDGET_HEIGHT = 20;
    private static final int BUTTON_GAP = 8;
    private static final int BUTTON_WIDTH = (FIELD_WIDTH - BUTTON_GAP) / 2;
    private static final int COLUMN_GAP = 6;

    private static final int TEST_WIDTH = 46;
    private static final int LANGUAGE_LABEL_WIDTH = 58;
    /** Gap between the two language checkboxes, wider than the columns' so the pair reads as a pair. */
    private static final int LANGUAGE_GAP = 12;
    /** The box itself plus the space before its label: what a {@link Checkbox} needs beyond its text. */
    private static final int CHECKBOX_PADDING = 24;
    private static final int LINE_HEIGHT = 11;

    /** The one language code that is not {@link CompanionSettings#DEFAULT_LANGUAGE}. */
    private static final String PORTUGUESE = "pt_br";

    private static final int INTRO_Y = 24;
    private static final int LANGUAGE_ROW_Y = 40;
    private static final int KEY_LABEL_Y = LANGUAGE_ROW_Y + WIDGET_HEIGHT + 10;
    private static final int KEY_FIELD_Y = KEY_LABEL_Y + 12;
    private static final int STATUS_Y = KEY_FIELD_Y + WIDGET_HEIGHT + 5;
    private static final int NO_AI_ROW_Y = STATUS_Y + LINE_HEIGHT + 4;
    private static final int PERSONALITY_ROW_Y = NO_AI_ROW_Y + WIDGET_HEIGHT + 4;
    private static final int BUTTONS_Y = PERSONALITY_ROW_Y + WIDGET_HEIGHT + BUTTON_GAP;
    private static final int PANEL_HEIGHT = BUTTONS_Y + WIDGET_HEIGHT + PADDING;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int HINT_COLOR = 0xFF707070;
    private static final int GOOD_COLOR = 0xFF2E7D32;
    private static final int BAD_COLOR = 0xFFB3261E;

    /** The packet refuses anything longer, so there is no point letting it be typed. */
    private static final int MAX_KEY_LENGTH = 256;

    private final Screen parent;

    /** Kept from the constructor so saving here never rewrites a model the config screen picked. */
    private final String model;

    /**
     * What is typed and chosen, held on the screen rather than read off the widgets: a resize or a
     * fullscreen toggle re-runs {@link #init}, and none of these answers should survive that as
     * whatever happens to be on disk.
     */
    private String keyText;
    private String language;
    private boolean withoutAi;
    /** The personality for the next Jester; written with the rest on Start. */
    private Personality personality;
    /**
     * Whether the last test of the <em>current</em> key text came back as anything but a refusal.
     * Typing clears it: a verdict belongs to the key it was asked about.
     */
    private boolean keyAccepted;

    private EditBox keyBox;
    private Button testButton;
    private Button startButton;
    private LanguageBox englishBox;
    private LanguageBox portugueseBox;

    /** The verdict on the last Test, or null when none has been asked for on this screen. */
    private Component status;
    private int statusColor = HINT_COLOR;

    public CompanionWelcomeScreen(Screen parent) {
        super(Component.translatable("gui.companion.welcome.title"));
        this.parent = parent;

        CompanionCredentials credentials = CredentialsFile.load();
        this.keyText = credentials.apiKey();
        this.model = credentials.model();

        CompanionSettings settings = SettingsFile.load();
        // Before the first save there is no stored language worth trusting — it is the record's
        // default, not a choice — so the client's own language is the better guess. After it, the
        // stored one is the answer, and this screen is only being re-read.
        this.language = settings.welcomeSeen() ? settings.language() : clientLanguage();
        this.withoutAi = !settings.aiEnabled();
        this.personality = Personality.byId(settings.personality());
    }

    /**
     * The mod language closest to the one Minecraft itself is running in.
     *
     * <p>Only two exist, so this is a question with one interesting answer: a client in any flavour
     * of Portuguese starts on Portuguese, everyone else on English. Better than always landing on
     * English, which is a checkbox a Brazilian player has to notice and move on a screen they see
     * once.
     */
    private static String clientLanguage() {
        String code = Minecraft.getInstance().getLanguageManager().getSelected();
        if (code == null) {
            return CompanionSettings.DEFAULT_LANGUAGE;
        }
        return code.trim().toLowerCase(Locale.ROOT).startsWith("pt")
                ? PORTUGUESE
                : CompanionSettings.DEFAULT_LANGUAGE;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int contentLeft = left + PADDING;

        Component english = Component.translatable("gui.companion.config.language.en");
        Component portuguese = Component.translatable("gui.companion.config.language.pt");
        int englishWidth = CHECKBOX_PADDING + this.font.width(english);
        this.englishBox = this.addRenderableWidget(new LanguageBox(
                CompanionSettings.DEFAULT_LANGUAGE, contentLeft + LANGUAGE_LABEL_WIDTH,
                top + LANGUAGE_ROW_Y, englishWidth, WIDGET_HEIGHT, english, this::chooseLanguage));
        this.portugueseBox = this.addRenderableWidget(new LanguageBox(
                PORTUGUESE, contentLeft + LANGUAGE_LABEL_WIDTH + englishWidth + LANGUAGE_GAP,
                top + LANGUAGE_ROW_Y, CHECKBOX_PADDING + this.font.width(portuguese),
                WIDGET_HEIGHT, portuguese, this::chooseLanguage));
        // Puts the ticks where the field says, rather than trusting two independently built widgets
        // to agree: exactly one of the pair is on, always, and this is the one place that decides it.
        this.chooseLanguage(this.language);

        this.keyBox = new EditBox(this.font, contentLeft, top + KEY_FIELD_Y,
                FIELD_WIDTH - TEST_WIDTH - COLUMN_GAP, WIDGET_HEIGHT,
                Component.translatable("gui.companion.config.api_key"));
        this.keyBox.setMaxLength(MAX_KEY_LENGTH);
        // Masking at render time only, exactly as the config screen does it: the box still holds
        // the real key, so paste, selection and the cursor all keep working.
        this.keyBox.setFormatter((visible, offset) ->
                KeyMask.apply(this.keyBox.getValue(), visible, offset));
        this.keyBox.setValue(this.keyText);
        this.keyBox.setResponder(text -> {
            if (text.equals(this.keyText)) {
                return;
            }
            // A verdict is about one key. The moment the key changes, the mod knows nothing about
            // what is in the field again, and Start goes back to waiting for an answer.
            this.keyText = text;
            this.keyAccepted = false;
            this.status = null;
            this.updateStart();
        });
        this.addRenderableWidget(this.keyBox);
        this.setInitialFocus(this.keyBox);

        this.testButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.config.test"), button -> this.test())
                .bounds(contentLeft + FIELD_WIDTH - TEST_WIDTH, top + KEY_FIELD_Y, TEST_WIDTH,
                        WIDGET_HEIGHT)
                .build());

        Component withoutAiLabel = Component.translatable("gui.companion.welcome.without_ai");
        this.addRenderableWidget(new Checkbox(contentLeft, top + NO_AI_ROW_Y,
                CHECKBOX_PADDING + this.font.width(withoutAiLabel), WIDGET_HEIGHT, withoutAiLabel,
                this.withoutAi) {
            @Override
            public void onPress() {
                super.onPress();
                CompanionWelcomeScreen.this.withoutAi = this.selected();
                CompanionWelcomeScreen.this.updateAiFields();
            }
        });

        // Opens the choice and comes back here: init runs again on the way back, so the label below
        // is rebuilt with whatever was confirmed. Nothing reaches the disk until Start.
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.personality.button",
                                Component.translatable(this.personality.nameKey())),
                        button -> this.minecraft.setScreen(new PersonalityScreen(this,
                                Component.translatable("gui.companion.personality.title.next"),
                                this.personality, chosen -> this.personality = chosen, () -> { })))
                .bounds(contentLeft, top + PERSONALITY_ROW_Y, FIELD_WIDTH, WIDGET_HEIGHT)
                .build());

        this.startButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.welcome.start"),
                        button -> this.start())
                .bounds(contentLeft, top + BUTTONS_Y, BUTTON_WIDTH, WIDGET_HEIGHT)
                .build());
        // Leaving without answering is allowed, and costs the player nothing but seeing this screen
        // again next launch: welcomeSeen is only ever written by Start.
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.welcome.later"),
                        button -> this.onClose())
                .bounds(contentLeft + BUTTON_WIDTH + BUTTON_GAP, top + BUTTONS_Y, BUTTON_WIDTH,
                        WIDGET_HEIGHT)
                .build());

        this.updateAiFields();
    }

    /**
     * Makes {@code code} the chosen language and the pair of checkboxes say so.
     *
     * <p>Same rule as the config screen: whichever box was pressed, both are then set from the
     * field, so clicking the one already ticked leaves it ticked instead of turning the language
     * off — there is no "no language".
     */
    private void chooseLanguage(String code) {
        this.language = PORTUGUESE.equals(code) ? PORTUGUESE : CompanionSettings.DEFAULT_LANGUAGE;
        this.englishBox.setSelected(!PORTUGUESE.equals(this.language));
        this.portugueseBox.setSelected(PORTUGUESE.equals(this.language));
    }

    /** Greys out the key row while "play without AI" is ticked, and brings it back when it is not. */
    private void updateAiFields() {
        this.keyBox.active = !this.withoutAi;
        this.keyBox.setEditable(!this.withoutAi);
        this.testButton.active = !this.withoutAi;
        this.updateStart();
    }

    /**
     * The gate on Start: an explicit "no AI", or a key this mod has seen an answer about.
     *
     * <p>Nothing else opens it — not a pasted key, not a saved one. The point of the screen is that
     * whoever leaves it has been told, once, whether their setup works.
     */
    private void updateStart() {
        this.startButton.active = this.withoutAi || this.keyAccepted;
    }

    /**
     * Asks OpenRouter about the key <em>in the field</em>, not the saved one — the point is to
     * check a key before committing to it.
     *
     * <p>Testa a key <em>aparada</em>, a mesma que {@link CompanionCredentials} vai guardar: sem o
     * trim, uma key colada com um espaco ou um \n no fim nao entra no header HTTP e volta como
     * recusada, enquanto o Comecar aceita a mesma key e ela funciona.
     */
    private void test() {
        this.testButton.active = false;
        this.status = null;

        Minecraft client = this.minecraft;
        KeyCheck.run(this.keyBox.getValue().trim()).thenAccept(result -> client.execute(() -> {
            if (this.testButton != null) {
                // Through updateAiFields rather than straight to true: the checkbox may well have
                // been ticked while the request was in flight, and the button belongs to it then.
                this.updateAiFields();
            }
            this.showVerdict(result);
        }));
    }

    /** Turns a verdict into the line under the field, and into whether Start lights up. */
    private void showVerdict(KeyCheck.Result result) {
        switch (result.status()) {
            case VALID -> {
                this.status = result.credit() == null
                        ? Component.translatable("gui.companion.config.test.valid_only")
                        : Component.translatable("gui.companion.config.test.valid", result.credit());
                this.statusColor = GOOD_COLOR;
            }
            case REJECTED -> {
                this.status = Component.translatable("gui.companion.config.test.rejected");
                this.statusColor = BAD_COLOR;
            }
            case OFFLINE -> {
                this.status = Component.translatable("gui.companion.welcome.test.offline");
                this.statusColor = BAD_COLOR;
            }
        }
        // Only a refusal is an answer about the key. Silence from the network is an answer about
        // the network, and holding the player on this screen over it punishes the wrong thing.
        this.keyAccepted = result.status() != KeyCheck.Status.REJECTED;
        this.updateStart();
    }

    /**
     * Writes both files and hands the player back to the menu they came from.
     *
     * <p>Uma escrita que falhou nao fecha a tela: o cache em memoria faria a sessao funcionar como
     * se estivesse tudo certo e a decisao sumiria no proximo boot, sem o jogador nunca ter sido
     * avisado. A linha de status vira o aviso, e o Comecar continua ali para uma segunda tentativa.
     */
    private void start() {
        String key = this.keyBox.getValue().trim();
        // Only when there is something to write: an empty field here means "no key yet", not
        // "delete the key I set up from the config screen last week".
        if (!key.isEmpty()
                && !CredentialsFile.save(new CompanionCredentials(key, this.model))) {
            this.status = Component.translatable("gui.companion.config.save.failed");
            this.statusColor = BAD_COLOR;
            return;
        }

        // personalityIntroSeen too: whoever chose here has already met the personalities, and the
        // one-time introduction for players who had the mod before would only repeat this.
        CompanionSettings settings = new CompanionSettings(this.language, !this.withoutAi, true,
                this.personality.id(), true);
        if (!SettingsFile.save(settings)) {
            this.status = Component.translatable("gui.companion.config.save.failed_settings");
            this.statusColor = BAD_COLOR;
            return;
        }

        // Same packet the client sends at login, and under the same condition: a server that does
        // not have the mod has nothing registered to read this channel, and sending anyway is how a
        // client gets itself kicked for an unknown packet. There is no connection at all on the
        // first run — this is for the player who reopened the screen from the config screen.
        if (this.minecraft != null && this.minecraft.getConnection() != null
                && ModNetwork.CHANNEL.isRemotePresent(
                        this.minecraft.getConnection().getConnection())) {
            ModNetwork.CHANNEL.sendToServer(new CredentialsPacket(CredentialsFile.load(), settings));
        }
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        Panel.draw(graphics, left, top, PANEL_WIDTH, PANEL_HEIGHT);

        graphics.drawCenteredString(this.font, this.title, this.width / 2, top + 8, TEXT_COLOR);
        graphics.drawString(this.font, Component.translatable("gui.companion.welcome.intro"),
                left + PADDING, top + INTRO_Y, HINT_COLOR, false);

        graphics.drawString(this.font, Component.translatable("gui.companion.config.language"),
                left + PADDING, top + LANGUAGE_ROW_Y + (WIDGET_HEIGHT - 8) / 2, TEXT_COLOR, false);
        graphics.drawString(this.font, Component.translatable("gui.companion.config.api_key"),
                left + PADDING, top + KEY_LABEL_Y, TEXT_COLOR, false);

        // One line, two jobs: where to get a key until the player asks whether theirs works.
        Component line = this.status == null
                ? Component.translatable("gui.companion.config.api_key.hint")
                : this.status;
        int color = this.status == null ? HINT_COLOR : this.statusColor;
        graphics.drawString(this.font, line, left + PADDING, top + STATUS_Y, color, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
