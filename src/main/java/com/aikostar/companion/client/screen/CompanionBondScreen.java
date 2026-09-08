package com.aikostar.companion.client.screen;

import com.aikostar.companion.bond.Bond;
import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.client.ClientBond;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.network.AskQuestionPacket;
import com.aikostar.companion.network.ModNetwork;
import com.aikostar.companion.qna.QnaQuestion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * The bond screen: the bar, and the nineteen questions under it.
 *
 * <p>It <b>always</b> opens — Jester close, far, dead or in an unloaded chunk. The number comes
 * from {@link ClientBond}, never from the entity, which is the whole reason the bond lives on the
 * player instead of on the companion.
 *
 * <p>Clicking a question sends it to the server and closes the panel; the answer arrives as an
 * ordinary local line, indistinguishable from anything else the Jester says.
 */
public class CompanionBondScreen extends Screen {
    /**
     * Ate onde procurar um Jester: o maior alcance que alguma pergunta tem.
     *
     * <p>Achar o mais proximo dentro disso e o suficiente — quem decide se cada linha acende e o
     * proprio {@link QnaQuestion#getReach()}, com a distancia que sai daqui.
     */
    private static final double SEARCH_RANGE = QnaQuestion.SHOUT_RANGE;

    private static final int PANEL_WIDTH = 216;
    private static final int PADDING = 8;
    private static final int CONTENT_WIDTH = PANEL_WIDTH - 2 * PADDING;

    /** Distance from the top of the panel to each piece, in the order they are drawn. */
    private static final int TITLE_Y = 7;
    private static final int BAR_Y = 24;
    private static final int BAR_HEIGHT = 10;
    private static final int BAR_LABEL_Y = 38;
    private static final int LIST_Y = 52;

    /**
     * Folga entre o aviso de "longe demais" e a lista, quando o aviso esta la.
     *
     * <p>Zero quando nao esta: a tela com o Jester por perto e exatamente a de antes, sem um vao
     * sobrando onde o aviso ficaria.
     */
    private static final int WARNING_GAP = 5;

    /** Empty space kept above and below the panel when the list is taller than the screen. */
    private static final int SCREEN_MARGIN = 20;
    /** Enough for a couple of rows: below this the panel would be a slit, better to overflow. */
    private static final int MIN_LIST_HEIGHT = 48;

    private static final int BAR_BORDER = 0xFF373737;
    private static final int BAR_TRACK = 0xFF101010;
    private static final int BAR_FILL = 0xFF3FBF5F;
    private static final int TEXT_COLOR = 0xFF404040;

    /** O aviso de "longe demais". Vermelho seco, para nao se confundir com o resto do texto. */
    private static final int WARNING_COLOR = 0xFFA03028;

    private QnaList questions;

    /**
     * Blocos ate o Jester mais proximo quando a tela foi montada, ou infinito se nao havia nenhum.
     */
    private double jesterDistance = Double.POSITIVE_INFINITY;

    /**
     * O aviso ja quebrado na largura do painel, ou vazio quando ha Jester por perto.
     *
     * <p>Quebrado uma vez no {@code init}, e nao a cada frame: a largura do painel e fixa e o
     * idioma nao muda com a tela aberta.
     */
    private List<FormattedCharSequence> warning = List.of();

    /** Quanto o aviso ocupa, contando a folga ate a lista. Zero quando nao ha aviso. */
    private int warningHeight;

    private int left;
    private int top;
    private int panelHeight;

    public CompanionBondScreen() {
        super(Component.translatable("gui.companion.bond.title"));
    }

    @Override
    protected void init() {
        // Antes da altura da lista, porque o aviso rouba espaco dela: sem isto o painel cresceria
        // para fora da tela justamente quando ela e baixa.
        this.jesterDistance = findJesterDistance();
        this.warning = warningFor(this.jesterDistance);
        this.warningHeight = this.warning.isEmpty()
                ? 0
                : this.warning.size() * this.font.lineHeight + WARNING_GAP;

        int listTop = LIST_Y + this.warningHeight;
        int listHeight = Math.max(MIN_LIST_HEIGHT, Math.min(
                QnaQuestion.values().length * QnaList.rowHeight(),
                this.height - 2 * SCREEN_MARGIN - listTop - PADDING));

        this.panelHeight = listTop + listHeight + PADDING;
        this.left = (this.width - PANEL_WIDTH) / 2;
        this.top = (this.height - this.panelHeight) / 2;

        this.questions = this.addRenderableWidget(new QnaList(this.minecraft,
                this.left + PADDING, this.top + listTop, CONTENT_WIDTH, listHeight,
                ClientBond.tier(), this::ask));
        this.questions.setDistance(this.jesterDistance);
    }

    /**
     * O aviso a desenhar para uma dada distancia, ja quebrado na largura do painel.
     *
     * <p>Tres estados, e nao dois: com o Jester dentro do alcance de conversa nao ha aviso; alguns
     * blocos alem dele a lista apaga mas a chamada continua, e e isso que o texto tem de dizer, ou
     * o jogador le "longe demais" e nao tenta a unica linha que ainda responde; mais longe que um
     * grito, nada funciona.
     */
    private List<FormattedCharSequence> warningFor(double distance) {
        if (distance <= QnaQuestion.HEARING_RANGE) {
            return List.of();
        }
        String key = distance <= QnaQuestion.SHOUT_RANGE
                ? "gui.companion.bond.shout_only"
                : "gui.companion.bond.no_jester";
        return this.font.split(Component.translatable(key), CONTENT_WIDTH);
    }

    /**
     * Refaz a tela quando o Jester entra ou sai do alcance com o painel aberto.
     *
     * <p>A tela nao pausa o jogo, entao o Jester continua andando embaixo dela — ele pode se
     * afastar sozinho, ou chegar. Decidido so na abertura, o aviso mentiria nos dois sentidos: o
     * jogador ficaria com a lista morta depois de o Jester ter voltado, sem nada dizendo que agora
     * pode. Refazer so no tick em que o estado vira custa a rolagem da lista e nada mais.
     */
    @Override
    public void tick() {
        // So quando a faixa muda, e nao a cada passo do Jester: remontar a tela custa a rolagem da
        // lista, e a distancia crua muda em todo tick de um Jester que esta andando.
        double distance = findJesterDistance();
        if (band(distance) != band(this.jesterDistance)) {
            this.rebuildWidgets();
        }
    }

    /** Em qual dos tres estados uma distancia cai: dentro, so o grito alcanca, ou fora. */
    private static int band(double distance) {
        if (distance <= QnaQuestion.HEARING_RANGE) {
            return 0;
        }
        return distance <= QnaQuestion.SHOUT_RANGE ? 1 : 2;
    }

    /**
     * Sends the question to the server and closes, without waiting for an answer.
     *
     * <p>Exactly what the gift button does, and for the same reason: waiting would leave the panel
     * hanging over a Jester that has already reacted.
     *
     * <p>No cooldown and no disabling of the row afterwards. Insisting is allowed and rewarded with
     * new lines, and the client does not know where the chain is — it should not be guessing.
     */
    private void ask(QnaQuestion question) {
        ModNetwork.CHANNEL.sendToServer(new AskQuestionPacket(question));
        this.onClose();
    }

    /**
     * Blocos ate o Jester mais proximo dentro de {@link #SEARCH_RANGE}, ou infinito se nao ha um.
     *
     * <p>Ownership is not part of the search: the client is never told who owns a companion, and
     * this is only a visual hint — the server revalidates the question when it arrives. A player
     * has at most one companion anyway.
     */
    private double findJesterDistance() {
        LocalPlayer player = this.minecraft == null ? null : this.minecraft.player;
        if (player == null) {
            return Double.POSITIVE_INFINITY;
        }
        return player.level().getEntitiesOfClass(CompanionEntity.class,
                        player.getBoundingBox().inflate(SEARCH_RANGE))
                .stream()
                .mapToDouble(player::distanceTo)
                .min()
                .orElse(Double.POSITIVE_INFINITY);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        Panel.draw(graphics, this.left, this.top, PANEL_WIDTH, this.panelHeight);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.top + TITLE_Y,
                TEXT_COLOR);

        this.drawBar(graphics);
        this.drawWarning(graphics);

        super.render(graphics, mouseX, mouseY, partialTick);

        // Uma ordem apagada por vinculo baixo tem o mesmo cinza da lista inteira apagada, entao a
        // diferenca so aparece aqui: sem isto o jogador ve tres linhas mortas e nenhum motivo.
        QnaQuestion locked = this.questions.lockedQuestionAt(mouseX, mouseY);
        if (locked != null) {
            this.setTooltipForNextRenderPass(Component.translatable("gui.companion.bond.locked",
                    Component.translatable(locked.getRequiredTier().getTranslationKey())));
        }
    }

    /**
     * O motivo de a lista estar cinza, escrito acima dela.
     *
     * <p>Era um tooltip, e um tooltip so aparece para quem passa o mouse por cima de uma lista que
     * ja parece morta — ninguem procura explicacao em cima do que nao responde. Fixo no painel, a
     * regra e lida antes da primeira tentativa em vez de depois da terceira.
     */
    private void drawWarning(GuiGraphics graphics) {
        int y = this.top + LIST_Y;
        for (FormattedCharSequence line : this.warning) {
            graphics.drawString(this.font, line, this.width / 2 - this.font.width(line) / 2, y,
                    WARNING_COLOR, false);
            y += this.font.lineHeight;
        }
    }

    /** The track, the fill, and the "Bond 342 / 1000 — Familiar" line under them. */
    private void drawBar(GuiGraphics graphics) {
        int bond = ClientBond.get();
        BondTier tier = ClientBond.tier();

        int barLeft = this.left + PADDING;
        int barTop = this.top + BAR_Y;

        graphics.fill(barLeft - 1, barTop - 1, barLeft + CONTENT_WIDTH + 1, barTop + BAR_HEIGHT + 1,
                BAR_BORDER);
        graphics.fill(barLeft, barTop, barLeft + CONTENT_WIDTH, barTop + BAR_HEIGHT, BAR_TRACK);

        // A bond of 0 draws an empty bar rather than no bar: the track is what says there is a
        // scale at all.
        int filled = (int) ((long) CONTENT_WIDTH * bond / Bond.MAX);
        if (filled > 0) {
            graphics.fill(barLeft, barTop, barLeft + filled, barTop + BAR_HEIGHT, BAR_FILL);
        }

        // One key for the whole line, with the three values as arguments, so pt_br can reorder it.
        Component label = Component.translatable("gui.companion.bond.bar", bond, Bond.MAX,
                Component.translatable(tier.getTranslationKey()));
        graphics.drawString(this.font, label, barLeft, this.top + BAR_LABEL_Y, TEXT_COLOR, false);
    }

    /** A menu over a mob that goes on living in the world: pausing single player would be wrong. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Opens the screen, from the key binding. */
    public static void open() {
        Minecraft.getInstance().setScreen(new CompanionBondScreen());
    }
}
