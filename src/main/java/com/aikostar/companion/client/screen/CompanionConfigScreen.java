package com.aikostar.companion.client.screen;

import com.aikostar.companion.client.config.CredentialsFile;
import com.aikostar.companion.client.config.KeyCheck;
import com.aikostar.companion.client.config.ModelCatalog;
import com.aikostar.companion.client.config.ModelCatalog.ModelInfo;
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
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Where the player pastes their own OpenRouter key, picks the model it pays for, chooses the
 * language the Jester speaks and decides whether the AI is running at all. Reached by the
 * <b>Config</b> button in the mod list, which works from the main menu too — the whole point being
 * that this is configurable before a world, and therefore before a companion, exists.
 *
 * <p>Nothing on this screen touches the server until Save, and the model list it offers is fetched
 * by {@link ModelCatalog} rather than baked in, so a catalog that turns over weekly does not date
 * the mod.
 */
public class CompanionConfigScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PADDING = 10;
    private static final int FIELD_WIDTH = PANEL_WIDTH - 2 * PADDING;
    private static final int WIDGET_HEIGHT = 20;
    private static final int BUTTON_GAP = 8;
    private static final int BUTTON_WIDTH = (FIELD_WIDTH - BUTTON_GAP) / 2;
    private static final int COLUMN_GAP = 6;

    private static final int TEST_WIDTH = 46;
    private static final int SEARCH_WIDTH = 116;
    private static final int MODEL_LABEL_WIDTH = 44;
    /** The button that reopens the welcome screen, sitting at the end of the language row. */
    private static final int TUTORIAL_WIDTH = 68;
    private static final int LANGUAGE_LABEL_WIDTH = 58;
    /** Gap between the two language checkboxes, wider than the columns' so the pair reads as a pair. */
    private static final int LANGUAGE_GAP = 12;
    /** The box itself plus the space before its label: what a {@link Checkbox} needs beyond its text. */
    private static final int CHECKBOX_PADDING = 24;

    /** The one language code that is not {@link CompanionSettings#DEFAULT_LANGUAGE}. */
    private static final String PORTUGUESE = "pt_br";

    private static final int LABEL_Y = 26;
    private static final int FIELD_Y = 38;
    private static final int STATUS_Y = 62;
    private static final int MODEL_ROW_Y = 74;
    private static final int LIST_Y = 98;
    private static final int LIST_HEIGHT = 80;
    private static final int LANGUAGE_ROW_Y = LIST_Y + LIST_HEIGHT + BUTTON_GAP;
    /** The line under the checkboxes, used only when they are locked. Reserved either way so the
     * panel does not change height between the main menu and in-game. */
    private static final int LANGUAGE_HINT_Y = LANGUAGE_ROW_Y + WIDGET_HEIGHT + 3;
    private static final int LANGUAGE_HINT_HEIGHT = 11;
    private static final int AI_ROW_Y = LANGUAGE_HINT_Y + LANGUAGE_HINT_HEIGHT + 2;
    private static final int PERSONALITY_ROW_Y = AI_ROW_Y + WIDGET_HEIGHT + 4;
    /** Two lines under the personality button: what the choice applies to, and what it does not. */
    private static final int PERSONALITY_HINT_Y = PERSONALITY_ROW_Y + WIDGET_HEIGHT + 3;
    private static final int PERSONALITY_HINT_LINES = 2;
    private static final int HINT_LINE_HEIGHT = 10;
    private static final int BUTTONS_Y = PERSONALITY_HINT_Y + PERSONALITY_HINT_LINES * HINT_LINE_HEIGHT + 4;
    private static final int PANEL_HEIGHT = BUTTONS_Y + WIDGET_HEIGHT + PADDING;

    private static final int TEXT_COLOR = 0xFF404040;
    private static final int HINT_COLOR = 0xFF707070;
    private static final int GOOD_COLOR = 0xFF2E7D32;
    private static final int BAD_COLOR = 0xFFB3261E;

    /** The packet refuses anything longer, so there is no point letting it be typed. */
    private static final int MAX_KEY_LENGTH = 256;
    /** Same cap the packet puts on the model slug. */
    private static final int MAX_MODEL_LENGTH = 128;
    /** A search term longer than this is not narrowing anything down. */
    private static final int MAX_SEARCH_LENGTH = 64;

    private final Screen parent;

    /**
     * The chosen slug, held here rather than read off the list: a rebuild of the list — a filter
     * change, the catalog landing — must not lose what the player picked.
     */
    private String selectedModel;
    /**
     * What is typed in the two fields, held here for the same reason as {@link #selectedModel}: a
     * resize or a fullscreen toggle re-runs {@link #init}, and a key pasted but not yet saved must
     * not be quietly replaced by whatever is still on disk.
     */
    private String keyText;
    private String searchText = "";
    /**
     * The language code the checkboxes stand for, held here for the same reason as
     * {@link #selectedModel}: the widgets are rebuilt by every resize, the choice is not.
     */
    private String language;
    /**
     * Whether "play without AI" is ticked, held here for the same reason as {@link #language}.
     * Stored inverted from {@link CompanionSettings#aiEnabled()} because the checkbox is phrased as
     * the opt-out, exactly as the welcome screen phrases it.
     */
    private boolean withoutAi;
    /**
     * The personality for the next Jester, held here for the same reason as {@link #language}.
     * Written by Save; a Jester that already exists never reads it.
     */
    private Personality personality;
    /** Survives the re-{@link #init} a window resize causes. */
    private boolean freeOnly = true;
    /** The last catalog state the list was built for, so {@link #tick} can spot it changing. */
    private ModelCatalog.State builtFor;

    private EditBox keyBox;
    private EditBox searchBox;
    private Checkbox freeOnlyBox;
    private LanguageBox englishBox;
    private LanguageBox portugueseBox;
    private Button testButton;
    private ModelList modelList;

    /** The verdict on the last Test, or null when none has been asked for on this screen. */
    private Component testStatus;
    private int testStatusColor = HINT_COLOR;

    public CompanionConfigScreen(Screen parent) {
        super(Component.translatable("gui.companion.config.title"));
        this.parent = parent;
        CompanionCredentials saved = CredentialsFile.load();
        this.selectedModel = saved.model();
        this.keyText = saved.apiKey();
        CompanionSettings settings = SettingsFile.load();
        this.language = settings.language();
        this.withoutAi = !settings.aiEnabled();
        this.personality = Personality.byId(settings.personality());
    }

    @Override
    protected void init() {
        // Public endpoint, no key, once per game run: safe to ask every time the screen opens.
        ModelCatalog.load();

        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int contentLeft = left + PADDING;

        this.keyBox = new EditBox(this.font, contentLeft, top + FIELD_Y,
                FIELD_WIDTH - TEST_WIDTH - COLUMN_GAP, WIDGET_HEIGHT,
                Component.translatable("gui.companion.config.api_key"));
        this.keyBox.setMaxLength(MAX_KEY_LENGTH);
        // Masking at render time only: the box still holds the real key, so paste, selection and
        // the cursor all keep working without reimplementing any of them.
        this.keyBox.setFormatter((visible, offset) ->
                KeyMask.apply(this.keyBox.getValue(), visible, offset));
        this.keyBox.setValue(this.keyText);
        this.keyBox.setResponder(text -> this.keyText = text);
        this.addRenderableWidget(this.keyBox);
        this.setInitialFocus(this.keyBox);

        this.testButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.config.test"), button -> this.test())
                .bounds(contentLeft + FIELD_WIDTH - TEST_WIDTH, top + FIELD_Y, TEST_WIDTH,
                        WIDGET_HEIGHT)
                .build());

        Component freeLabel = Component.translatable("gui.companion.config.free_only");
        this.freeOnlyBox = this.addRenderableWidget(new Checkbox(
                contentLeft + MODEL_LABEL_WIDTH, top + MODEL_ROW_Y,
                CHECKBOX_PADDING + this.font.width(freeLabel), WIDGET_HEIGHT, freeLabel,
                this.freeOnly) {
            @Override
            public void onPress() {
                super.onPress();
                CompanionConfigScreen.this.freeOnly = this.selected();
                CompanionConfigScreen.this.refreshList();
            }
        });

        this.searchBox = new EditBox(this.font, contentLeft + FIELD_WIDTH - SEARCH_WIDTH,
                top + MODEL_ROW_Y, SEARCH_WIDTH, WIDGET_HEIGHT,
                Component.translatable("gui.companion.config.search"));
        this.searchBox.setMaxLength(MAX_SEARCH_LENGTH);
        this.searchBox.setHint(Component.translatable("gui.companion.config.search"));
        // O valor antes do responder: a lista ainda nao existe neste ponto do init, e um responder
        // ja ligado chamaria refreshList com ela nula.
        this.searchBox.setValue(this.searchText);
        this.searchBox.setResponder(text -> {
            this.searchText = text;
            this.refreshList();
        });
        this.addRenderableWidget(this.searchBox);

        this.modelList = this.addRenderableWidget(new ModelList(this.minecraft, contentLeft,
                top + LIST_Y, FIELD_WIDTH, LIST_HEIGHT, id -> this.selectedModel = id));

        Component english = Component.translatable("gui.companion.config.language.en");
        Component portuguese = Component.translatable("gui.companion.config.language.pt");
        int englishWidth = CHECKBOX_PADDING + this.font.width(english);
        this.englishBox = new LanguageBox(CompanionSettings.DEFAULT_LANGUAGE,
                contentLeft + LANGUAGE_LABEL_WIDTH, top + LANGUAGE_ROW_Y, englishWidth,
                WIDGET_HEIGHT, english, this::chooseLanguage);
        this.portugueseBox = new LanguageBox(PORTUGUESE,
                contentLeft + LANGUAGE_LABEL_WIDTH + englishWidth + LANGUAGE_GAP,
                top + LANGUAGE_ROW_Y, CHECKBOX_PADDING + this.font.width(portuguese),
                WIDGET_HEIGHT, portuguese, this::chooseLanguage);

        // A world loaded means a server is already holding this player's language for the session;
        // letting the box move here would show a choice that only takes effect at the next login.
        boolean locked = this.minecraft != null && this.minecraft.level != null;
        this.englishBox.active = !locked;
        this.portugueseBox.active = !locked;
        this.addRenderableWidget(this.englishBox);
        this.addRenderableWidget(this.portugueseBox);
        // Puts the ticks where the field says, rather than trusting two independently built widgets
        // to agree: exactly one of the pair is on, always, and this is the one place that decides it.
        this.chooseLanguage(this.language);

        // The welcome screen, on demand. It runs once per install and asks two questions worth
        // revisiting, so there has to be a way back to it short of deleting settings.json. It opens
        // with this screen as its parent and never touches welcomeSeen on the way in: choosing to
        // reopen a screen is not the same as never having seen it.
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.config.tutorial"),
                        button -> this.minecraft.setScreen(new CompanionWelcomeScreen(this)))
                .bounds(contentLeft + FIELD_WIDTH - TUTORIAL_WIDTH, top + LANGUAGE_ROW_Y,
                        TUTORIAL_WIDTH, WIDGET_HEIGHT)
                .build());

        // The AI switch, on its own row and never greyed out. Unlike the language, this one takes
        // effect the moment Save sends the packet — the entity asks the store per line — so there
        // is no reason to hold it back to the main menu. It is deliberately independent of the key
        // field: turning the AI off is not deleting a key, and the key stays typed and saved for
        // whenever it comes back on.
        Component withoutAiLabel = Component.translatable("gui.companion.welcome.without_ai");
        this.addRenderableWidget(new Checkbox(contentLeft, top + AI_ROW_Y,
                CHECKBOX_PADDING + this.font.width(withoutAiLabel), WIDGET_HEIGHT, withoutAiLabel,
                this.withoutAi) {
            @Override
            public void onPress() {
                super.onPress();
                CompanionConfigScreen.this.withoutAi = this.selected();
            }
        });

        // Same button as the welcome screen's. Coming back from the choice re-runs init, which
        // rebuilds this label with the new name; the disk only hears about it on Save.
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.personality.button",
                                Component.translatable(this.personality.nameKey())),
                        button -> this.minecraft.setScreen(new PersonalityScreen(this,
                                Component.translatable("gui.companion.personality.title.next"),
                                this.personality, chosen -> this.personality = chosen, () -> { })))
                .bounds(contentLeft, top + PERSONALITY_ROW_Y, FIELD_WIDTH, WIDGET_HEIGHT)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.config.save"), button -> this.save())
                .bounds(contentLeft, top + BUTTONS_Y, BUTTON_WIDTH, WIDGET_HEIGHT)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.companion.config.cancel"),
                        button -> this.onClose())
                .bounds(contentLeft + BUTTON_WIDTH + BUTTON_GAP, top + BUTTONS_Y, BUTTON_WIDTH,
                        WIDGET_HEIGHT)
                .build());

        this.builtFor = null;
        this.refreshList();
    }

    /**
     * Picks up the catalog landing. The fetch resolves on a network thread, so instead of reaching
     * into the widgets from there we watch the state from the client thread and rebuild once when
     * it moves.
     */
    @Override
    public void tick() {
        super.tick();
        if (ModelCatalog.state() != this.builtFor) {
            this.refreshList();
        }
    }

    /**
     * Makes {@code code} the chosen language and the pair of checkboxes say so.
     *
     * <p>Two checkboxes are used rather than one, or a cycling button, because the player has to be
     * able to <em>see</em> which language is on without reading a label that changed — and because
     * the welcome screen asks the same question in the same shape.
     *
     * <p>{@link Checkbox} has no radio group, so exclusivity is this method: whichever box was
     * pressed, both are then set from the field, which also means clicking the one already ticked
     * leaves it ticked instead of turning the language off — there is no "no language".
     */
    private void chooseLanguage(String code) {
        this.language = PORTUGUESE.equals(code) ? PORTUGUESE : CompanionSettings.DEFAULT_LANGUAGE;
        this.englishBox.setSelected(!PORTUGUESE.equals(this.language));
        this.portugueseBox.setSelected(PORTUGUESE.equals(this.language));
    }

    /** Rebuilds the rows from the catalog, the checkbox and the search field, in that order. */
    private void refreshList() {
        ModelCatalog.State state = ModelCatalog.state();
        this.builtFor = state;

        if (state == ModelCatalog.State.LOADING) {
            this.modelList.setMessage(Component.translatable("gui.companion.config.loading"));
            return;
        }

        List<ModelInfo> visible = this.visibleModels();
        if (visible.isEmpty()) {
            // Only reachable through the search box, and only there because search is allowed to
            // hide even the chosen model. A list of nothing has to say so: an empty black well
            // reads as a broken screen rather than as an answer.
            this.modelList.setMessage(Component.translatable("gui.companion.config.no_results"));
            return;
        }

        Component notice = state == ModelCatalog.State.FAILED
                ? Component.translatable("gui.companion.config.offline")
                : null;
        this.modelList.setModels(visible, this.selectedModel, notice);
    }

    /**
     * The models to show: the catalog narrowed by the checkbox, then by the search term.
     *
     * <p>The chosen model is put back at the top whenever the filters would have dropped it —
     * including when it is a slug the catalog has never heard of, typed into the file by hand. A
     * screen that silently forgets what the player picked is worse than one showing an odd row.
     * Search is the exception: it is a question being asked, so it is allowed to hide the answer.
     */
    private List<ModelInfo> visibleModels() {
        String query = this.searchBox.getValue().trim().toLowerCase(Locale.ROOT);

        List<ModelInfo> visible = new ArrayList<>();
        boolean hasSelected = false;
        for (ModelInfo model : ModelCatalog.models()) {
            if (this.freeOnly && !model.free()) {
                continue;
            }
            if (!query.isEmpty() && !model.matches(query)) {
                continue;
            }
            visible.add(model);
            hasSelected |= model.id().equals(this.selectedModel);
        }

        if (!hasSelected) {
            ModelInfo known = ModelCatalog.byId(this.selectedModel);
            ModelInfo chosen = known != null
                    ? known
                    : new ModelInfo(this.selectedModel, this.selectedModel, 0, false);
            if (query.isEmpty() || chosen.matches(query)) {
                visible.add(0, chosen);
            }
        }

        return visible;
    }

    /**
     * Asks OpenRouter about the key <em>in the field</em>, not the saved one — the point is to
     * check a key before committing to it.
     *
     * <p>Costs nothing and spends no tokens, so the only thing stopping a second press is the one
     * already in flight.
     *
     * <p>Testa a key <em>aparada</em>, a mesma que {@link CompanionCredentials} vai guardar: sem o
     * trim, uma key colada com um espaco ou um \n no fim nao entra no header HTTP e volta como
     * recusada, enquanto o Salvar aceita a mesma key e ela funciona.
     */
    private void test() {
        this.testButton.active = false;
        this.testStatus = null;

        Minecraft client = this.minecraft;
        KeyCheck.run(this.keyBox.getValue().trim()).thenAccept(result -> client.execute(() -> {
            if (this.testButton != null) {
                this.testButton.active = true;
            }
            this.showVerdict(result);
        }));
    }

    /** Turns a verdict into the line under the field. */
    private void showVerdict(KeyCheck.Result result) {
        switch (result.status()) {
            case VALID -> {
                this.testStatus = result.credit() == null
                        ? Component.translatable("gui.companion.config.test.valid_only")
                        : Component.translatable("gui.companion.config.test.valid",
                                result.credit());
                this.testStatusColor = GOOD_COLOR;
            }
            case REJECTED -> {
                this.testStatus = Component.translatable("gui.companion.config.test.rejected");
                this.testStatusColor = BAD_COLOR;
            }
            case OFFLINE -> {
                this.testStatus = Component.translatable("gui.companion.config.test.offline");
                this.testStatusColor = BAD_COLOR;
            }
        }
    }

    /**
     * Writes the key and the model to disk and, if there is a server listening, tells it now.
     *
     * <p>Uma escrita que falhou nao fecha a tela: o cache em memoria faria a sessao funcionar como
     * se estivesse tudo certo e a key sumiria no proximo boot, sem o jogador nunca ter sido avisado.
     * A linha de status vira o aviso, e o Salvar continua ali para uma segunda tentativa.
     */
    private void save() {
        CompanionCredentials credentials = new CompanionCredentials(this.keyBox.getValue(),
                this.selectedModel.length() > MAX_MODEL_LENGTH
                        ? CompanionCredentials.DEFAULT_MODEL
                        : this.selectedModel);
        if (!CredentialsFile.save(credentials)) {
            this.testStatus = Component.translatable("gui.companion.config.save.failed");
            this.testStatusColor = BAD_COLOR;
            return;
        }

        // The two flags are read back off disk rather than remembered from the constructor: this
        // screen does not show them, and saving a stale copy of a field it does not show is how a
        // setting silently reverts.
        CompanionSettings previous = SettingsFile.load();
        CompanionSettings settings = new CompanionSettings(this.language, !this.withoutAi,
                previous.welcomeSeen(), this.personality.id(), previous.personalityIntroSeen());
        if (!SettingsFile.save(settings)) {
            this.testStatus = Component.translatable("gui.companion.config.save.failed_settings");
            this.testStatusColor = BAD_COLOR;
            return;
        }

        // Same packet the client sends at login, and under the same condition: a server that does
        // not have the mod has nothing registered to read this channel, and sending anyway is how a
        // client gets itself kicked for an unknown packet.
        if (this.minecraft != null && this.minecraft.getConnection() != null
                && ModNetwork.CHANNEL.isRemotePresent(
                        this.minecraft.getConnection().getConnection())) {
            ModNetwork.CHANNEL.sendToServer(new CredentialsPacket(credentials, settings));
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
        graphics.drawString(this.font, Component.translatable("gui.companion.config.api_key"),
                left + PADDING, top + LABEL_Y, TEXT_COLOR, false);

        // One line, two jobs: where to get a key until the player asks whether theirs works.
        Component status = this.testStatus == null
                ? Component.translatable("gui.companion.config.api_key.hint")
                : this.testStatus;
        int statusColor = this.testStatus == null ? HINT_COLOR : this.testStatusColor;
        graphics.drawString(this.font, status, left + PADDING, top + STATUS_Y, statusColor, false);

        graphics.drawString(this.font, Component.translatable("gui.companion.config.model"),
                left + PADDING, top + MODEL_ROW_Y + (WIDGET_HEIGHT - 8) / 2, TEXT_COLOR, false);

        graphics.drawString(this.font, Component.translatable("gui.companion.config.language"),
                left + PADDING, top + LANGUAGE_ROW_Y + (WIDGET_HEIGHT - 8) / 2, TEXT_COLOR, false);
        // Only when the boxes are grey, and for that exact reason: greyed-out controls with no
        // explanation read as a bug, and the answer — "not while a world is open" — is not
        // guessable from anything else on screen.
        if (this.englishBox != null && !this.englishBox.active) {
            graphics.drawString(this.font,
                    Component.translatable("gui.companion.config.language.locked"),
                    left + PADDING, top + LANGUAGE_HINT_Y, HINT_COLOR, false);
        }

        // Without this, changing the choice here with a Jester already in the world looks broken:
        // the Jester keeps the personality it was born with.
        int hintY = top + PERSONALITY_HINT_Y;
        List<FormattedCharSequence> hint = this.font.split(
                Component.translatable("gui.companion.personality.config_hint"), FIELD_WIDTH);
        for (int i = 0; i < Math.min(hint.size(), PERSONALITY_HINT_LINES); i++) {
            graphics.drawString(this.font, hint.get(i), left + PADDING, hintY + i * HINT_LINE_HEIGHT,
                    HINT_COLOR, false);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
