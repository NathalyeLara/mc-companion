package com.aikostar.companion.qna;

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
 * <p>All nineteen show from the start, none locked behind bond. The joke is asking <i>"Can I see
 * your face?"</i> early and getting a <i>"You'll have to earn that."</i>; hiding the question kills
 * it and throws away the cold answers already written for it.
 */
public enum QnaQuestion {
    WHO_ARE_YOU("who_are_you"),
    WHAT_ARE_YOU("what_are_you"),
    I_LOVE_YOU("i_love_you"),
    HELLO("hello"),
    COME_TO_ME("come_to_me", QnaEffect.COME),
    GOOD_BOY("good_boy"),
    SORRY("sorry"),
    DO_SOMETHING_COOL("do_something_cool"),
    ARE_YOU_HUNGRY("are_you_hungry"),
    SAVE_ME("save_me", QnaEffect.DEFEND_MODE),
    IM_SCARED("im_scared"),
    IS_THE_MASK_IMPORTANT("is_the_mask_important"),
    TELL_ME_A_JOKE("tell_me_a_joke"),
    SIT_DOWN("sit_down", QnaEffect.SIT),
    THANK_YOU("thank_you"),
    YOURE_FUNNY("youre_funny"),
    GOODBYE("goodbye"),
    CALM_DOWN("calm_down", QnaEffect.CALM),
    CAN_I_SEE_YOUR_FACE("can_i_see_your_face");

    /** Name of the file in {@code data/companion/qna/}, and what travels in the packet. */
    private final String id;

    /** Behaviour this question is meant to trigger. Reserved — see {@link QnaEffect}. */
    private final QnaEffect effect;

    QnaQuestion(String id) {
        this(id, QnaEffect.NONE);
    }

    QnaQuestion(String id, QnaEffect effect) {
        this.id = id;
        this.effect = effect;
    }

    /**
     * Name of this question's file in {@code data/companion/qna/} — {@code i_love_you} is
     * {@code i_love_you.json} — and the id that travels in the packet from the screen.
     */
    public String getId() {
        return this.id;
    }

    /** Translation key of the button label. */
    public String getTranslationKey() {
        return "gui.companion.qna." + this.id;
    }

    /** Behaviour this question is meant to trigger. Nothing reads it yet — see {@link QnaEffect}. */
    public QnaEffect getEffect() {
        return this.effect;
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
