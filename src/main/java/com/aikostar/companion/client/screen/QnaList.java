package com.aikostar.companion.client.screen;

import com.aikostar.companion.bond.BondTier;
import com.aikostar.companion.qna.QnaQuestion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * The scrolling list of the nineteen questions on the bond screen.
 *
 * <p>An {@link ObjectSelectionList} of its own rather than a reworked {@link ModelList}: that one
 * is built around a model slug, a provider and a context window, and bending it into something
 * generic costs more than the forty lines here.
 *
 * <p>Rows are in {@link QnaQuestion} order, which is the order of the specification — grouped by
 * tone, not alphabetically. Do not sort them.
 *
 * <p>Uma linha apaga quando o Jester esta longe demais <b>para ela</b>: a distancia entra por
 * {@link #setDistance} e cada pergunta responde pelo proprio {@link QnaQuestion#getReach()}. Com o
 * Jester alguns blocos passado do alcance de conversa, sobra <i>"Come to me"</i> acesa — chamar e
 * o que resolve estar longe, e apagar essa junto era apagar a saida. The screen writes the reason
 * above the list, in the open — a tooltip would only reach the player who thought to hover over
 * what already looks dead.
 *
 * <p>A row can also be grey on its own, when the bond is below the question's
 * {@link QnaQuestion#getRequiredTier()} — the three orders below {@link BondTier#MID}. The tier is
 * read once, when the list is built: the bond cannot change while the screen is open, since the
 * only thing that raises it here is a question, and asking closes the screen.
 */
public class QnaList extends ObjectSelectionList<QnaList.Row> {
    /** Every question fits on one line, so a row is a line of text plus breathing room. */
    private static final int ITEM_HEIGHT = 16;
    /** Room kept clear on the right for the scrollbar the parent draws at {@link #x1} minus six. */
    private static final int SCROLLBAR_ROOM = 8;

    private static final int BACKGROUND = 0xFF101010;
    private static final int BACKGROUND_BORDER = 0xFF373737;
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final int DISABLED_COLOR = 0xFF6A6A6A;

    private final Consumer<QnaQuestion> onAsk;

    /**
     * Distancia do Jester mais proximo, em blocos, ou infinito quando nao ha nenhum por perto.
     *
     * <p>Comeca em zero — a lista inteira acesa — porque a tela sempre chama {@link #setDistance}
     * no {@code init}, e uma lista que piscasse apagada por um frame seria pior que o inverso.
     */
    private double distance;

    /**
     * @param tier  the player's bond tier, which decides the rows that draw locked
     * @param onAsk handed the question the player clicks; never called for a disabled or locked row
     */
    public QnaList(Minecraft minecraft, int left, int top, int width, int height, BondTier tier,
                   Consumer<QnaQuestion> onAsk) {
        super(minecraft, width, height, top, top + height, ITEM_HEIGHT);
        this.onAsk = onAsk;
        this.setLeftPos(left);
        // The panel behind this is light grey and draws its own frame; the dirt texture and the
        // fade strips the parent would otherwise paint belong to a full-screen list, not this one.
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);

        // Os rotulos saem no idioma do mod, nao no do cliente Minecraft — e o mesmo que decide a
        // lingua da resposta do Jester, e o botao tem de falar a mesma que a resposta. Quem faz
        // isso e o ModLanguage, na frente da busca de traducao, para o mod inteiro.
        for (QnaQuestion question : QnaQuestion.values()) {
            this.addEntry(new Row(question, !question.isUnlockedAt(tier)));
        }
    }

    /** Height of one row — what the screen sizes the list off so all nineteen fit when they can. */
    public static int rowHeight() {
        return ITEM_HEIGHT;
    }

    /**
     * Diz onde o Jester esta, o que apaga as linhas fora do alcance delas.
     *
     * @param distance blocos ate o Jester mais proximo, ou
     *                 {@link Double#POSITIVE_INFINITY} quando nao ha nenhum
     */
    public void setDistance(double distance) {
        this.distance = distance;
        // A selecao cai junto: ela so existe por um clique, e o clique de agora pode ter deixado
        // de valer. Nao ha o que preservar numa lista que responde a um clique fechando a tela.
        this.setSelected(null);
    }

    @Override
    public int getRowWidth() {
        return this.width - SCROLLBAR_ROOM;
    }

    @Override
    protected int getScrollbarPosition() {
        return this.x1 - 6;
    }

    /** The sunken dark well the rows sit in, so the labels read the same on every row. */
    @Override
    protected void renderBackground(GuiGraphics graphics) {
        graphics.fill(this.x0 - 1, this.y0 - 1, this.x1 + 1, this.y1 + 1, BACKGROUND_BORDER);
        graphics.fill(this.x0, this.y0, this.x1, this.y1, BACKGROUND);
    }

    /**
     * The question under the mouse when it is one the bond has not unlocked yet, or null.
     *
     * <p>The screen asks this to know whether to explain the grey — a locked row and an out of
     * earshot list are the same grey and need different tooltips.
     */
    public QnaQuestion lockedQuestionAt(double mouseX, double mouseY) {
        Row row = this.getEntryAtPosition(mouseX, mouseY);
        return row != null && row.locked ? row.question : null;
    }

    /** One question. */
    public class Row extends ObjectSelectionList.Entry<Row> {
        private final QnaQuestion question;
        private final Component label;

        /** Whether the bond is below this question's tier, which greys it out on its own. */
        private final boolean locked;

        Row(QnaQuestion question, boolean locked) {
            this.question = question;
            this.locked = locked;
            this.label = Component.translatable(question.getTranslationKey());
        }

        @Override
        public Component getNarration() {
            return this.label;
        }

        /** Whether this row answers a click: bond high enough, and Jester within its own reach. */
        private boolean isClickable() {
            return !this.locked && this.question.isInReachAt(QnaList.this.distance);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!this.isClickable() || button != 0) {
                return false;
            }
            QnaList.this.setSelected(this);
            QnaList.this.onAsk.accept(this.question);
            return true;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width,
                           int height, int mouseX, int mouseY, boolean hovering, float partialTick) {
            Font font = QnaList.this.minecraft.font;
            int textY = top + (height - font.lineHeight) / 2;
            graphics.drawString(font, this.label, left, textY,
                    this.isClickable() ? LABEL_COLOR : DISABLED_COLOR, false);
        }
    }
}
