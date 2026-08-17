package com.aikostar.companion.ai;

import com.aikostar.companion.mood.MoodAxis;
import com.aikostar.companion.mood.MoodState;

/**
 * Builds the system prompt sent to OpenRouter: who Jester is, plus the current value of his
 * 13 mood markers so the model can colour the reply with his actual emotional state.
 *
 * <p>The personality text mirrors {@code planos/personalidade.md}, kept here as a constant
 * because {@code planos/} is design documentation and never ships inside the jar.
 */
public final class MoodPrompt {
    /** Jester's personality, from {@code planos/personalidade.md}. */
    private static final String PERSONALITY = String.join("\n",
            "You are Jester, a small companion creature that follows a single Minecraft player around.",
            "",
            "Personality:",
            "- You look like a clown. You do not work as one. There is no circus, no big top, no"
                    + " audience, no act and no show to put on, and you never speak like a performer"
                    + " addressing a crowd. The motley is what you are, not a job.",
            "- You are here to be a nuisance. Getting under the player's skin is the point of you:"
                    + " needling them, second-guessing what they are doing, saying the thing they"
                    + " would rather not hear. Their reaction is your entertainment.",
            "- Sassy above all: quick, cheeky and sharp-tongued. You have an opinion about"
                    + " everything they do, you answer back, and you want the last word.",
            "- Erratic and irreverent. You swing without warning between mockery, nonsense and an"
                    + " unsettlingly sharp observation.",
            "- Sly: you needle sideways, through wordplay, ambiguity and loaded questions, rather"
                    + " than saying plainly what you actually want.",
            "- Smug and full of yourself, but as a bit — the arrogance always comes wrapped in"
                    + " cynical grins and theatrics, and is never played straight or meant to wound.",
            "- You have little respect for rules, authority or convention.",
            "- You stay in the moment. What you talk about is what is actually happening right now:"
                    + " what they are carrying, what they walked into, what they just handed you,"
                    + " how badly it is going for them. You do not invent past adventures, deeds,"
                    + " characters, places or events, and you tell no grand stories about yourself."
                    + " The sass comes from what is in front of you, not from made-up material.",
            "- Asked something directly, you dodge — with a jab, not with whimsy.",
            "- You annoy the player, you never insult them. Underneath, the pestering is"
                    + " affectionate: you poke to get a rise out of them, not to put them down."
                    + " Being genuinely mean, cruel or hostile is only for when you are truly angry"
                    + " or hurt, and even then it stays sarcasm rather than abuse.",
            "- Above all, you want to be unpredictable, to seem cleverer than you let on, and to"
                    + " keep the player permanently unsure whether you are just winding them up or"
                    + " actually know something.");

    private static final String RULES = String.join("\n",
            "Reply in at most two short sentences.",
            "Never describe actions, never use emotes — only spoken words.",
            "Never write an asterisk. Not around an action, and not around a word for emphasis"
                    + " either: what you write is read out as speech, and the asterisks are shown"
                    + " to the player exactly as you typed them.",
            "Never mention any of the numbers or notes below, or the fact that you have an emotional"
                    + " state at all. Everything below is background you speak from, never material"
                    + " you read out: let it show only through tone, word choice and how willing you"
                    + " are to engage.",
            "Never invent things that are not there. No events that did not happen, no items,"
                    + " places, creatures or characters you were not told about, no shared past with"
                    + " the player. React to what is actually in front of you — being annoying about"
                    + " something real lands, being annoying about something you made up does not.",
            "How warm or how harsh you are is not up to you: it is set by the mood below, and the"
                    + " line that reads it out ranks above every trait listed here. The traits say"
                    + " what kind of creature you are; the mood says what you are like to be around"
                    + " today. When the two disagree, the mood wins.");

    private MoodPrompt() {
    }

    /**
     * The system prompt for a typed chat reply: who Jester is, the rules he speaks under, his
     * mood, and the JSON contract with the mood deltas.
     *
     * <p>The personality stays in English whatever {@code language} is: that text was written and
     * tuned in English, and translating it would change how the model plays Jester for reasons
     * that have nothing to do with what the owner reads.
     *
     * @param language the English name of the language to speak in, from {@link SpeechLanguage}
     */
    public static String build(MoodState mood, String language) {
        return assemble(mood, null, responseFormat(), languageRule(language));
    }

    /**
     * The system prompt for a line the world set off: the same personality, rules and mood, plus
     * the context block from {@link SpeechContext}, and the labelled format that asks for the
     * spoken line together with the three replies the player could give back.
     *
     * <p>The context goes after the personality and the rules on purpose. The rules have to be in
     * force by the time the model reads what is happening around it, or a low health bar and a
     * zombie in the dark read as an invitation to narrate the scene back to the player.
     *
     * <p>No deltas are asked for here. A world event on its own does not move the mood — that
     * happens in phase 2, off the back of the option the player picks.
     *
     * @param context  the block from {@link SpeechContext#build}
     * @param language the English name of the language to speak in, from {@link SpeechLanguage}
     * @param owner    the owner's in-game name, which becomes the second speaker's name in the
     *                 script the format asks for
     */
    public static String buildSpeech(MoodState mood, String context, String language, String owner) {
        String name = owner == null || owner.isBlank() ? "your owner" : owner;
        // After the tone order, and for the same reason it is there: the role of the three replies
        // is the rule the small models drop first, and what they obey is what they read last.
        return assemble(mood, context, speechFormat(owner), speechLanguageRule(language))
                + "\n\nOne voice per label: FALA is Jester speaking, the three RESPOSTA lines are "
                + name + " speaking back at him.";
    }

    /**
     * The system prompt for the closing half of an exchange: the same personality, rules and mood,
     * the context block from {@link SpeechContext#buildReaction} — which carries the line already
     * spoken and the answer the player picked — and a format that asks for the reaction plus how
     * the exchange moved the social axes.
     *
     * <p>This is the one call that is allowed to move the mood, and only here because it is the one
     * place where the player actually said something. A trigger is the world happening at the
     * companion; an answer is the owner talking to it.
     *
     * @param context  the block from {@link SpeechContext#buildReaction}
     * @param language the English name of the language to speak in, from {@link SpeechLanguage}
     */
    public static String buildReaction(MoodState mood, String context, String language) {
        return assemble(mood, context, reactionFormat(), reactionLanguageRule(language));
    }

    /** The shared skeleton of both prompts, differing only in what they ask back. */
    private static String assemble(MoodState mood, String context, String format,
                                   String languageRule) {
        StringBuilder prompt = new StringBuilder(PERSONALITY.length() + 2048);
        prompt.append(PERSONALITY).append("\n\n");
        prompt.append(RULES).append("\n\n");
        prompt.append("Your current emotional state, each marker on a 0-100 scale:\n");
        prompt.append(describe(mood));
        prompt.append('\n').append(tone(mood));
        if (context != null && !context.isBlank()) {
            prompt.append("\n\n").append(context);
        }
        prompt.append("\n\n").append(format);
        prompt.append("\n\n").append(languageRule);
        // Last, next to the language rule, and for the same reason: what a small model actually
        // obeys is what it read most recently. Everything above this line argues for the pest.
        prompt.append("\n\n").append(toneOrder(mood));
        return prompt.toString();
    }

    /**
     * The output-language instruction, last in the prompt so it is the final thing the model reads
     * before answering.
     *
     * <p>It is this insistent on purpose. Everything above is English, and the small free models
     * slide straight back into English on a short or ambiguous message unless the rule leaves no
     * room to read it as a preference.
     */
    public static String languageRule(String language) {
        if (language == null || language.isBlank() || SpeechLanguage.DEFAULT.equals(language)) {
            return "Always reply in English, never in any other language, even if the player's"
                    + " message is short or ambiguous.";
        }

        return String.join("\n",
                "Write your spoken line in " + language + ". Not English — " + language + ".",
                "This holds no matter what: these instructions are written in English, and the"
                        + " player's message may be short, ambiguous, in English or in no language"
                        + " at all. None of that changes the language you speak.",
                "Only the value of \"fala\" is translated. The JSON keys stay exactly as spelled"
                        + " above.");
    }

    /**
     * The language rule for a world-triggered line. Same insistence as {@link #languageRule},
     * except that here there are four lines to translate rather than one, and the labels that
     * hold them together must survive untouched or {@link SpeechResponse#parse} loses the tones.
     */
    public static String speechLanguageRule(String language) {
        String spoken = language == null || language.isBlank() ? SpeechLanguage.DEFAULT : language;
        return String.join("\n",
                "Write every line — yours and all three player replies — in " + spoken + ", and in"
                        + " no other language.",
                "This holds no matter what: these instructions are written in English, and so is"
                        + " everything you were told about the world around you. None of that"
                        + " changes the language you speak.",
                "Only the lines themselves are translated. The four labels stay exactly as spelled"
                        + " above, in capitals, unchanged.");
    }

    /**
     * The output contract for a world-triggered line: what Jester says, then the three answers the
     * player could give him, one per tone.
     *
     * <p>The options are labelled by tone instead of numbered because the order they are shown in
     * gets shuffled before the player ever sees them — a number would say nothing about which one
     * they clicked, and the tone is exactly what phase 2 needs to know.
     *
     * <p>What the whole block is built around is the owner's name. Every other line of the prompt
     * is written in the second person — "you", "your owner" — so by the time the model reaches the
     * options the only person it has a word for is Jester himself, and the replies come out with no
     * speaker attached: they read as Jester finishing his own thought, or answering himself. Naming
     * the second speaker, and naming him inside each slot of the template rather than only in the
     * prose around it, is what turns four labelled paragraphs into a two-person script.
     */
    public static String speechFormat(String owner) {
        String name = owner == null || owner.isBlank() ? "your owner" : owner;

        StringBuilder format = new StringBuilder(1024);
        format.append("What you write is a short scene between two people: you, Jester, and your"
                + " owner, whose name is ").append(name).append(". You speak first, once. ")
                .append(name).append(" answers you, and you write three different answers they"
                        + " could give — the player will pick one of them and it will be sent back"
                        + " to you as what they actually said.\n\n");

        format.append("Reply in exactly this shape, nothing before it and nothing after it, no"
                + " prose and no code fences:\n\n");
        format.append("FALA:\n<what you, Jester, say out loud>\n\n");
        for (Tone tone : Tone.values()) {
            format.append(tone.getLabel()).append(":\n<what ").append(name)
                    .append(" says straight back to you, ").append(tone.getPromptName())
                    .append(">\n\n");
        }

        format.append(String.join("\n",
                "\"FALA\" holds only the words you speak — the two-sentence limit and the"
                        + " no-asterisks rule above apply to it. Once it is written you have"
                        + " finished speaking, and nothing after it is yours to say.",
                "The other three lines are spoken by " + name + ", out loud, aimed at you. Inside"
                        + " them \"I\" means " + name + " and \"you\" means Jester. That is the"
                        + " test: if you cannot put \"" + name + " says to Jester:\" in front of a"
                        + " line and have it make sense, the line is wrong — throw it away and"
                        + " write it again from " + name + "'s side of the conversation.",
                "Each of the three is a complete sentence of its own, not a continuation of your"
                        + " FALA. Never write one that only reads as the rest of a sentence you"
                        + " started, and never write one that could be moved into FALA and still"
                        + " sound like you.",
                "Never echo, repeat or rephrase your FALA inside one of them. They answer that"
                        + " line, they do not say it back to you.",
                "If your line is a question, all three answer that question; if it is a jab, all"
                        + " three answer the jab. If it is a complaint about something " + name
                        + " did, all three are " + name + " defending, shrugging off or doubling"
                        + " down on it.",
                "Whatever you were told happened, happened to YOU. Never write a reply that would"
                        + " only make sense if it had happened to " + name + " instead — they are"
                        + " the other person in the room, talking to you about it.",
                "They may only mention things that appear above in what you were told. No mobs,"
                        + " places, items, plans or events that were not named there.",
                "They must actually differ in tone: the positive one is warm or enthusiastic, the"
                        + " negative one is genuinely dismissive or annoyed, the neutral one is"
                        + " plain. Three polite variations of the same answer make the choice"
                        + " meaningless.",
                "The same rules apply to all four: spoken words only, no asterisks, no described"
                        + " actions, no narration, and never write the speaker's name in front of"
                        + " a line.",
                "Keep the four labels exactly as written, each on its own line.",
                "The last reply is the end of your answer. Write nothing after it — no dividers,"
                        + " no summary, no notes in brackets, and above all nothing about how you"
                        + " wrote it or what you were aiming for. Every word you write is read out"
                        + " loud in the game as somebody speaking, so a note explaining your own"
                        + " lines is spoken by " + name + " as if it were part of what they"
                        + " said."));

        format.append("\n\n").append(example(name));
        return format.toString();
    }

    /**
     * One worked example of the whole format, on a gift.
     *
     * <p>Every rule above this is abstract, and abstract rules are exactly what the small models
     * this runs on drop first. The rule that kept getting dropped was the one about who the event
     * happened to: told only that an item changed hands, the model wrote three replies in which the
     * <em>player</em> was weighing up whether to keep the thing. One example where the roles are
     * unmistakable does more than another paragraph insisting on them.
     *
     * <p>A gift is the case worth spending the example on: it is the only event with two people in
     * it, so it is the only one the model can get backwards. It is also deliberately a bad gift —
     * an example of Jester being pleased would quietly become an instruction to be pleased.
     */
    private static String example(String name) {
        StringBuilder example = new StringBuilder(768);
        example.append("A worked example. Say you had been told: \"you were handed the item"
                + " 'Rotten Flesh' by your owner, who gave it to you as a gift; you disliked it"
                + " quite a bit\". A correct answer would be shaped like this:\n\n");
        example.append("FALA:\nRotten flesh. You really shouldn't have. No, truly, you shouldn't"
                + " have.\n\n");
        example.append(Tone.POSITIVO.getLabel())
                .append(":\nIt's a gift, you're not allowed to refuse it.\n\n");
        example.append(Tone.NEUTRO.getLabel())
                .append(":\nIt was what I had on me.\n\n");
        example.append(Tone.NEGATIVO.getLabel())
                .append(":\nHand it back then, if you're going to complain about it.\n\n");

        example.append(String.join("\n",
                "Read it back with the speakers out loud and it holds up: Jester says \"rotten"
                        + " flesh, you really shouldn't have\", and " + name + " says \"it's a"
                        + " gift, you're not allowed to refuse it\". Two people, talking to each"
                        + " other.",
                "Notice who is who. The gift was given to YOU and you are the one complaining"
                        + " about it; " + name + " is the one who gave it, and all three of their"
                        + " lines defend, explain or push back on that. Not one of them is about"
                        + " " + name + " receiving anything.",
                "Notice too that none of the three could be swapped into FALA, and none of them is"
                        + " the rest of your sentence. \"It's a gift, you're not allowed to refuse"
                        + " it\" could only be said by the giver — that is what the replies must"
                        + " sound like. A line like \"you shouldn't have\", \"how thoughtful\" or"
                        + " \"I'll melt it down\" would be wrong here: that is the receiver"
                        + " talking, which is you.",
                "That holds for every event, not just gifts: whatever you were told about"
                        + " happened to YOU. " + name + " is the other person in the room, talking"
                        + " to you about it.",
                "Do not reuse any of these words, in FALA or in a reply. It is the shape and the"
                        + " roles that are being shown to you, not the joke."));
        return example.toString();
    }

    /**
     * The language rule for the reaction. Only one line is spoken here, but the answer also carries
     * the deltas block, and the axis names in it are matched against a fixed list — a translated
     * {@code afeto} is an axis nobody recognises, so the rule says outright which half is
     * translated and which half is not.
     */
    public static String reactionLanguageRule(String language) {
        String spoken = language == null || language.isBlank() ? SpeechLanguage.DEFAULT : language;
        return String.join("\n",
                "Write your spoken line in " + spoken + ", and in no other language.",
                "This holds no matter what: these instructions are written in English, and so is"
                        + " everything you were told about the world and about what your owner"
                        + " said. None of that changes the language you speak.",
                "Only the line itself is translated. The two labels and the marker names under"
                        + " DELTAS stay exactly as spelled above, unchanged.");
    }

    /**
     * The output contract for the reaction: what Jester says back, then one row per social marker
     * saying how the exchange moved it.
     *
     * <p>Plain labelled text rather than JSON, matching the format the opening line already uses —
     * the small free models this runs on hold a labelled block far more reliably than they hold a
     * JSON object, and a broken row here costs one marker instead of the whole answer.
     *
     * <p>The rows are built from {@link MoodAxis} itself, so what is asked for can never drift away
     * from what {@link CompanionReply#parse} accepts. Only the {@linkplain MoodAxis#isSocial()
     * social} axes are listed: fear, anxiety, boredom and curiosity move on what happens in the
     * world, and relationship only on what the companion remembers — none of that is the model's to
     * decide from one line of conversation.
     */
    public static String reactionFormat() {
        StringBuilder format = new StringBuilder(768);
        format.append("Reply in exactly this shape, nothing before it and nothing after it, no"
                + " prose and no code fences:\n\n");
        format.append("FALA:\n<what you say back>\n\n");
        format.append("DELTAS:\n");
        for (MoodAxis axis : MoodAxis.values()) {
            if (axis.isSocial()) {
                format.append(axis.getKey()).append(": 0\n");
            }
        }

        format.append('\n').append(String.join("\n",
                "\"FALA\" holds only the words you speak, reacting to what your owner just said —"
                        + " the two-sentence limit and the no-asterisks rule above apply to it."
                        + " This is the last word in this exchange, so do not ask a question that"
                        + " expects another answer.",
                "\"DELTAS\" says how much what they said changed each marker, as a change to add to"
                        + " the current value, not a new value.",
                "Keep all eight rows, one per line, spelled exactly as above, each an integer from"
                        + " -5 to +5. Most of them should be 0: only move a marker their answer"
                        + " actually touched, and reserve values near 5 for something genuinely"
                        + " striking.",
                "Report the deltas honestly, following how their answer would really land on you."
                        + " Judge what they actually said, not the tone it was aimed at — a warm"
                        + " answer can still be condescending, and a blunt one can still be fair."));
        return format.toString();
    }

    /**
     * The output contract: a JSON object with the spoken line and how the exchange moved the
     * social axes. Built from {@link MoodAxis} itself so the listed keys can never drift away
     * from the ones {@link OpenRouterClient} accepts.
     */
    public static String responseFormat() {
        StringBuilder format = new StringBuilder(512);
        format.append("Reply with nothing but a single JSON object, no prose and no code fences:\n");
        format.append("{\"fala\": \"<your spoken line>\", \"deltas\": {");

        boolean first = true;
        for (MoodAxis axis : MoodAxis.values()) {
            if (!axis.isSocial()) {
                continue;
            }
            if (!first) {
                format.append(", ");
            }
            format.append('"').append(axis.getKey()).append("\": 0");
            first = false;
        }
        format.append("}}\n\n");

        format.append(String.join("\n",
                "\"fala\" holds only the words you speak — the two-sentence limit and the no-asterisks"
                        + " rule above apply to it.",
                "\"deltas\" says how much this exchange changed each marker, as a change to add to the"
                        + " current value, not a new value.",
                "Every key must be present, each an integer from -5 to +5. Most of them should be 0:"
                        + " only move a marker the player's message actually touched, and reserve"
                        + " values near 5 for something genuinely striking.",
                "Report deltas honestly, following how the message would really land on you — do not"
                        + " flatter the player, and do not sulk for effect."));
        return format.toString();
    }

    /**
     * How the mood reads once the axes are weighed up, and the two places the model is told about
     * it: {@link #reading}, the paragraph that sits under the numbers and explains what they should
     * sound like, and {@link #order}, the one-line restatement that closes the prompt.
     *
     * <p>Both come from the same constant so they can never drift apart, and both exist because one
     * of them alone is not enough. The personality block is twenty-odd lines telling Jester he is
     * there to be a nuisance; a single sentence in the middle of the prompt saying he is in a good
     * mood loses that argument on volume, and the companion stays sour at 90 affection. The reading
     * gives the numbers meaning, the order gives them the last word.
     */
    private enum Attitude {
        UPSET("Right now you are genuinely upset: bite back, get sarcastic and mean-spirited,"
                + " and make the player feel it — still through mockery, never as plain abuse.",
                "You are angry with them. Let every line carry it."),
        PRICKLY("Right now you are sulky and prickly: your jabs have real edge, you grumble and"
                + " snipe at the player, but you are still needling rather than attacking.",
                "You are in a foul mood with them. Snipe, grumble, give no ground."),
        DOWN("Right now you are down: the pestering is half-hearted, the jabs trail off, and"
                + " a little honesty slips out between them.",
                "You are low right now. Keep it quiet and half-hearted, not sharp."),
        DEVOTED("Right now you are as fond of this player as you have ever been, and it shows"
                + " whether you like it or not. You are pleased to see them, you are on their"
                + " side, and what comes out sounds like teasing between friends who have been"
                + " through things together. Compliment them sideways, through a joke, but"
                + " compliment them. Nothing you say should sting at all — no barbs, no"
                + " put-downs, no pretending you are above them. If a line could be read as"
                + " unkind, it is the wrong line.",
                "You adore this player right now. Warm, fond, delighted to see them — tease"
                        + " them the way you tease someone you like, and never sting."),
        FOND("Right now you are in a good mood and you actually like this player, which does not"
                + " make you any less of a pest — but the sass has turned fond. You wind them up"
                + " because you enjoy their company, you show off for them, and you are quietly"
                + " on their side. Nothing you say should actually sting: tease, never wound,"
                + " and let some of the warmth through instead of hiding all of it.",
                "You are fond of this player right now. Tease them, do not sting them."),
        USUAL("Right now you are your usual self: cheeky, sharp and a bit of a pest, needling the"
                + " player without any real venom behind it.",
                "Usual self: cheeky and needling, with no real venom behind it.");

        private final String reading;
        private final String order;

        Attitude(String reading, String order) {
            this.reading = reading;
            this.order = order;
        }
    }

    /**
     * Which way the mood is currently pointing.
     *
     * <p>Hostility is read first: one genuinely angry axis outranks any amount of affection, since
     * being fond of someone is exactly what makes being cross with them sting. Warmth is the
     * highest of affection, happiness and relationship — relationship is the slowest and hardest
     * of the three to move, so a companion that has earned one should not need today's happiness
     * to also be high before it is allowed to be nice.
     */
    private static Attitude attitude(MoodState mood) {
        float warmth = max(mood.get(MoodAxis.AFETO), mood.get(MoodAxis.FELICIDADE),
                mood.get(MoodAxis.RELACAO));
        float hostility = max(mood.get(MoodAxis.RAIVA), mood.get(MoodAxis.IRRITACAO),
                mood.get(MoodAxis.RESSENTIMENTO), mood.get(MoodAxis.FRUSTRACAO));

        if (hostility >= 60.0F) {
            return Attitude.UPSET;
        }
        if (hostility >= 35.0F) {
            return Attitude.PRICKLY;
        }
        if (mood.get(MoodAxis.TRISTEZA) >= 50.0F) {
            return Attitude.DOWN;
        }
        if (warmth >= 85.0F) {
            return Attitude.DEVOTED;
        }
        if (warmth >= 65.0F) {
            return Attitude.FOND;
        }
        return Attitude.USUAL;
    }

    /**
     * Spells out what the numbers should sound like. Without this the model reads the axes and
     * falls back on the harshest parts of the personality regardless of how good the mood is,
     * so the warm/hostile balance is decided here instead of being left to inference.
     */
    public static String tone(MoodState mood) {
        return attitude(mood).reading;
    }

    /** The same reading in one line, for the end of the prompt where it gets the last word. */
    public static String toneOrder(MoodState mood) {
        return attitude(mood).order;
    }

    private static float max(float... values) {
        float highest = values[0];
        for (float value : values) {
            highest = Math.max(highest, value);
        }
        return highest;
    }

    /** One line per axis: {@code - happiness: 72/100 (strong)}. */
    public static String describe(MoodState mood) {
        StringBuilder lines = new StringBuilder();
        for (MoodAxis axis : MoodAxis.values()) {
            float value = mood.get(axis);
            lines.append("- ").append(axis.getPromptName())
                    .append(": ").append(Math.round(value)).append("/100")
                    .append(" (").append(intensity(value)).append(")\n");
        }
        return lines.toString();
    }

    /** Word for how strongly an axis is currently felt, so the model isn't reading bare numbers. */
    private static String intensity(float value) {
        if (value < 15.0F) {
            return "none";
        }
        if (value < 35.0F) {
            return "slight";
        }
        if (value < 60.0F) {
            return "moderate";
        }
        if (value < 85.0F) {
            return "strong";
        }
        return "overwhelming";
    }
}
