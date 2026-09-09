package com.aikostar.companion.speech;

import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.nbt.CompoundTag;

/**
 * The one line a companion says the first time its owner comes close enough to hear it, and never
 * again.
 *
 * <p>No chance roll. Everything else in the local system is rationed because it repeats, and a
 * chance there only spreads the same lines out; here a failed roll would mean a player who simply
 * never hears the six opening lines, and there is no second chance to catch them. The opening is
 * the one moment the companion gets to introduce itself, so it always takes it.
 *
 * <p>It also ignores the shared silence floor. Respecting it would mean an opening swallowed
 * because something happened to speak twenty seconds earlier — a permanent loss to a transient
 * gate. It still arms the floor on the way out, like every other line, so nothing lands on top of
 * it.
 *
 * <p>Nothing about it reaches {@link CompanionEventLog}: it answers no event in the world, and the
 * AI has no use for "we met" as context.
 *
 * <p>Persisted, along with {@link Acquaintance}, and for the same reason — those two are the only
 * local speech state a restart may not forget. Cooldowns and recent lines cost a repeated line when
 * they reset; this one would replay a moment that is supposed to happen once in a companion's life.
 *
 * <p>Server thread only.
 */
public class FirstMeeting {
    /** The pool the opening lines live in, under {@code data/companion/speech}. */
    private static final String POOL = "first_meeting";

    private static final String TAG_GREETED = "Greeted";

    private boolean greeted;

    /**
     * Says the opening line once the owner is near, and latches the flag.
     *
     * <p>The flag is set only when a line actually reached the chat. A companion whose datapack is
     * missing the pool, or whose owner logged out between the proximity check and the send, has not
     * had its first meeting yet — burning the flag on a line nobody read would silence the moment
     * for good.
     */
    public void tick(CompanionEntity companion) {
        if (this.greeted || !companion.getEventLog().canSpeak()) {
            return;
        }
        if (LocalSpeech.force(companion, POOL)) {
            this.greeted = true;
        }
    }

    /**
     * Latches the flag without saying anything, so the opening never runs.
     *
     * <p>For the summoning scene, whose own lines are unmistakably a first meeting. The owner is
     * standing right next to the Jester at the moment he is born, so the proximity check would fire
     * within a tick or two and the player would read <em>two</em> introductions back to back. The
     * scene's lines are the ones that stay; {@code first_meeting.json} keeps its place in the
     * datapack, inert.
     */
    public void markGreeted() {
        this.greeted = true;
    }

    /** Whether the owner has already been greeted. For the debug readout. */
    public boolean hasGreeted() {
        return this.greeted;
    }

    /** Written only when set, so a companion that has met nobody adds nothing to the save. */
    public void save(CompoundTag tag) {
        if (this.greeted) {
            tag.putBoolean(TAG_GREETED, true);
        }
    }

    /** An absent tag reads as "not yet", which is where every companion starts. */
    public void load(CompoundTag tag) {
        this.greeted = tag.getBoolean(TAG_GREETED);
    }
}
