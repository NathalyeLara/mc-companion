package com.aikostar.companion.qna;

import com.aikostar.companion.bond.BondTier;

/**
 * The nineteen questions of the Q&amp;A menu, in the order of the specification.
 *
 * <p>The list lives in Java, not in a datapack: the screen is client side and a datapack is server
 * side, so a datapack list would need a login sync packet just to draw buttons, plus a story for a
 * client/server mismatch. Only the text — which is what gets tuned by ear — stays in
 * {@code data/companion/qna/}, like the rest of the local speech.
 *
 * <p><b>The order of the enum is the order on screen.</b> Do not sort alphabetically or by effect
 * when drawing: the file order groups the questions by tone — the identity ones first, the commands
 * in the middle, <i>"Can I see your face?"</i> last — and that is deliberate.
 *
 * <p>All nineteen show from the start. The joke is asking <i>"Can I see your face?"</i> early and
 * getting a <i>"You'll have to earn that."</i>; hiding the question kills it and throws away the
 * cold answers already written for it.
 *
 * <p>What the bond gates is <b>obedience</b>, not the asking: the three orders are greyed out below
 * {@link BondTier#MID}. See {@link #getRequiredTier()}.
 */
public enum QnaQuestion {
    WHO_ARE_YOU("who_are_you"),
    WHAT_ARE_YOU("what_are_you"),
    I_LOVE_YOU("i_love_you"),
    HELLO("hello"),
    COME_TO_ME("come_to_me", QnaEffect.COME, BondTier.MID),
    GOOD_BOY("good_boy"),
    SORRY("sorry"),
    DO_SOMETHING_COOL("do_something_cool", QnaEffect.PERFORM, BondTier.LOW),
    ARE_YOU_HUNGRY("are_you_hungry"),
    SAVE_ME("save_me", QnaEffect.DEFEND_MODE, BondTier.MID),
    IM_SCARED("im_scared"),
    IS_THE_MASK_IMPORTANT("is_the_mask_important"),
    TELL_ME_A_JOKE("tell_me_a_joke"),
    SIT_DOWN("sit_down", QnaEffect.SIT, BondTier.MID),
    THANK_YOU("thank_you"),
    YOURE_FUNNY("youre_funny"),
    GOODBYE("goodbye"),
    CALM_DOWN("calm_down", QnaEffect.CALM, BondTier.LOW),
    CAN_I_SEE_YOUR_FACE("can_i_see_your_face");

    /** How far the Jester may be and still hear a question — the range all but the call use. */
    public static final double HEARING_RANGE = 16.0D;

    /**
     * How far a shout carries: the reach of <i>"Come to me"</i>, and only of it.
     *
     * <p>Um Jester alguns blocos passado do alcance normal e justamente o caso em que chamar e o
     * que o jogador quer fazer, e era o caso em que a tela inteira apagava. Conversa continua
     * pedindo {@link #HEARING_RANGE} — ninguem conta piada gritando —, mas a chamada alcanca.
     */
    public static final double SHOUT_RANGE = 24.0D;

    /** Name of the file in {@code data/companion/qna/}, and what travels in the packet. */
    private final String id;

    /** Behaviour this question triggers on top of the line. See {@link QnaEffect}. */
    private final QnaEffect effect;

    /** Lowest bond tier that may ask this at all. See {@link #getRequiredTier()}. */
    private final BondTier requiredTier;

    QnaQuestion(String id) {
        this(id, QnaEffect.NONE, BondTier.LOW);
    }

    QnaQuestion(String id, QnaEffect effect, BondTier requiredTier) {
        this.id = id;
        this.effect = effect;
        this.requiredTier = requiredTier;
    }

    /**
     * Name of this question's file in {@code data/companion/qna/} — {@code i_love_you} is
     * {@code i_love_you.json} — and the id that travels in the packet from the screen.
     */
    public String getId() {
        return this.id;
    }

    /**
     * Translation key of the button label — one key per question, like any other line the mod draws.
     *
     * <p>It used to carry the language in the key name, {@code gui.companion.qna.hello.pt_br}, with
     * both lang files holding both suffixes: {@link net.minecraft.network.chat.Component} resolves
     * against the language the <i>Minecraft client</i> runs in, not the one the player picked for
     * the Jester, and duplicating the key was the only way the button could speak the answer's
     * language. {@link com.aikostar.companion.client.ModLanguage} now sits in front of that lookup
     * and does it for the whole mod, so the plain key is enough.
     */
    public String getTranslationKey() {
        return "gui.companion.qna." + this.id;
    }

    /**
     * Behaviour this question triggers on top of the line, applied by {@link QnaEffects#apply}.
     *
     * <p>{@link QnaEffect#NONE} for fourteen of the nineteen: most questions only speak.
     */
    public QnaEffect getEffect() {
        return this.effect;
    }

    /**
     * Whether the first answer of this question's chain pays the {@code +1} bond.
     *
     * <p>False for the three orders — <i>"Come to me"</i>, <i>"Save me"</i> and <i>"Sit down"</i>.
     * Bond is what the player earns by talking to the Jester, and ordering him around is not
     * talking to him: paying for an order turns the bond bar into a button to spam, and the written
     * answers already have him resenting exactly that.
     *
     * <p><i>"Calm down"</i> is deliberately not on the list. It is the one order that asks nothing
     * of him — it lets him stand down — and it reads as reassurance rather than a command.
     */
    public boolean givesBond() {
        return this != COME_TO_ME && this != SAVE_ME && this != SIT_DOWN;
    }

    /**
     * Lowest bond tier the player has to reach before this question may be asked at all.
     *
     * <p>{@link BondTier#LOW} — no gate — for sixteen of the nineteen. The three orders
     * <i>"Come to me"</i>, <i>"Save me"</i> and <i>"Sit down"</i> ask for {@link BondTier#MID}: a
     * Jester still in the hostile tier, the one answering <i>"I'm not your pet."</i>, has no reason
     * to take a command, and obedience is the thing the player is supposed to earn.
     *
     * <p><i>"Calm down"</i> is deliberately left open. It is the one order that asks nothing of him
     * — it lets him stand down — and gating it could strand a {@code LOW} player with a defend mode
     * they turned on before a {@code /companion bond set} put them back down there.
     */
    public BondTier getRequiredTier() {
        return this.requiredTier;
    }

    /**
     * How far the Jester may be from the player and still take this question.
     *
     * <p>{@link #HEARING_RANGE} para dezoito das dezenove. So <i>"Come to me"</i> vai ate
     * {@link #SHOUT_RANGE}: e uma chamada, nao uma conversa.
     */
    public double getReach() {
        return this == COME_TO_ME ? SHOUT_RANGE : HEARING_RANGE;
    }

    /** Whether a Jester {@code distance} blocks away is close enough to take this question. */
    public boolean isInReachAt(double distance) {
        return distance <= this.getReach();
    }

    /** Whether a player whose bond falls in the given tier may ask this question. */
    public boolean isUnlockedAt(BondTier tier) {
        return tier.ordinal() >= this.requiredTier.ordinal();
    }

    /**
     * The question with the given id, or {@code null} when no question has it.
     *
     * <p>Returns {@code null} rather than throwing because the caller is a packet handler taking an
     * id from a client, which it cannot trust.
     */
    public static QnaQuestion byId(String id) {
        for (QnaQuestion question : values()) {
            if (question.id.equals(id)) {
                return question;
            }
        }
        return null;
    }
}
