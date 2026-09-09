package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

import java.util.Map;

/**
 * Watches the biome under the companion and offers "walked into somewhere new" to the event log.
 *
 * <p>The position read is the <em>companion's</em>, not the owner's: it is the one reacting, and it
 * follows the owner around anyway.
 *
 * <p>Two filters stand between crossing a border and a line of dialogue. The dwell timer asks for
 * {@link Config#biomeDwellTicks} continuous ticks inside the new biome, which is what stops a
 * ragged coastline from firing dozens of events a minute. The revisit map then asks whether this
 * biome is new at all, or at least {@link Config#biomeRevisitTicks} stale.
 */
public class BiomeTrigger {
    /** How often the biome under the companion is read. Once a second is plenty for walking speed. */
    private static final int CHECK_INTERVAL = 20;

    /** NBT key of the biome visit log inside the companion's {@code Speech} tag. */
    private static final String TAG_BIOMES = "Biomes";

    /** Written pool for a biome nobody has commented on yet, when the AI is off. */
    private static final String FIRST_POOL = "biome_first";

    /** Written pool for a biome already spoken about, when the AI is off. */
    private static final String RETURN_POOL = "biome_return";

    private final CompanionEntity companion;

    /** The biomes already spoken about, with the game time of each line. Persisted. */
    private final VisitLog visited = new VisitLog();

    /** The biome the companion is standing in, or null before the first check. */
    private ResourceLocation currentBiome;

    /** Ticks spent inside {@link #currentBiome} so far, capped once the dwell time is met. */
    private int dwellTicks;

    /** Whether this stay in {@link #currentBiome} already had its shot. Reset by leaving it. */
    private boolean offered;

    public BiomeTrigger(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Advances the dwell timer and offers the event once it is due. Server side only. */
    public void tick() {
        if (this.companion.tickCount % CHECK_INTERVAL != 0) {
            return;
        }

        ResourceLocation biome = this.currentBiomeId();
        if (biome == null) {
            return;
        }

        if (!biome.equals(this.currentBiome)) {
            // Crossed a border: the clock restarts, and going back before it runs out costs the
            // trip everything it had counted.
            this.currentBiome = biome;
            this.dwellTicks = 0;
            this.offered = false;
        } else if (this.dwellTicks < Config.biomeDwellTicks) {
            this.dwellTicks += CHECK_INTERVAL;
        }

        if (this.offered || this.dwellTicks < Config.biomeDwellTicks) {
            return;
        }

        // With the AI off there is no call to make: the line comes out of a written pool, and the
        // readiness gate below guards an API call it is never going to reach. Same trade
        // {@link StructureTrigger#speakVillage} already makes for villages.
        if (!this.companion.isAiEnabled()) {
            this.speakLocally(biome);
            return;
        }

        // Held back rather than spent while the log cannot take it: no owner around, a call still
        // out, a cooldown running. All three pass on their own, and this same stay is still worth a
        // line when they do — a biome is large enough that its one shot may be the only one for a
        // very long walk.
        if (!this.companion.getEventLog().isReady()) {
            return;
        }

        this.offered = true;
        this.tryOffer(biome);
    }

    /**
     * Runs the freshness filter and hands the event over.
     *
     * <p>The timestamp is written only when the log accepts the event. Stamping it at trigger time
     * would lock a biome out for half an hour over a line that the 2-in-5 quota swallowed and the
     * player never saw.
     */
    private void tryOffer(ResourceLocation biome) {
        long now = this.companion.level().getGameTime();
        if (!this.visited.isDue(biome, now, Config.biomeRevisitTicks)) {
            return;
        }

        boolean firstVisit = this.visited.isFirstVisit(biome);
        SpeechEvent event = SpeechEvent.biome(readableName(biome), firstVisit, now);
        if (this.companion.getEventLog().offer(event)) {
            this.visited.markCommented(biome, now);
            CompanionSpeech.fire(this.companion, event);
        }
    }

    /**
     * Says the written biome line and files the visit, with the AI never hearing about it.
     *
     * <p>The freshness filter is the AI path's own, unchanged — half an hour before the same biome
     * is worth mentioning again. What is dropped is everything that only makes sense for a call
     * being paid for: the ninety-second cooldown and the quota token. A written line costs nothing,
     * so a player with the AI off can walk through five biomes and hear about all five, which is
     * the entire point of the mode.
     *
     * <p>What it does respect is the shared silence floor, which {@link LocalSpeech} checks — and a
     * line the floor drops leaves the stay unspent, to be tried again a second later rather than
     * lost for half an hour.
     *
     * <p>The event is recorded, not offered: the log still knows a biome was walked into, without
     * a cooldown armed or a token out of the bag.
     */
    private void speakLocally(ResourceLocation biome) {
        long now = this.companion.level().getGameTime();
        if (!this.visited.isDue(biome, now, Config.biomeRevisitTicks)) {
            this.offered = true;
            return;
        }

        boolean firstVisit = this.visited.isFirstVisit(biome);
        String name = readableName(biome);
        if (!LocalSpeech.speak(this.companion, firstVisit ? FIRST_POOL : RETURN_POOL,
                Map.of("name", name))) {
            return;
        }

        this.offered = true;
        this.visited.markCommented(biome, now);
        this.companion.getEventLog().record(SpeechEvent.biome(name, firstVisit, now));
    }

    /** The id of the biome under the companion, or null when it cannot be resolved. */
    private ResourceLocation currentBiomeId() {
        Holder<Biome> holder = this.companion.level().getBiome(this.companion.blockPosition());
        return holder.unwrapKey().map(key -> key.location()).orElse(null);
    }

    /**
     * The biome's name in the owner's own language — {@code "Taiga Nevada"} for a player reading
     * Portuguese, {@code "Snowy Taiga"} for one reading English.
     *
     * <p>It goes into the written line and into the prompt alike. The prompt stays in English
     * around it: the model is told what happened in English and told to answer in Portuguese, and
     * a Portuguese place name quoted inside that is the one thing it must not translate for
     * itself. Handing it the English name instead was what left the Jester saying "Birch Forest"
     * in the middle of a Portuguese sentence.
     */
    private String readableName(ResourceLocation biome) {
        return WorldNames.biome(this.companion.getOwnerLanguage(), biome);
    }

    /** The biome the companion is currently standing in, or null before the first check. */
    public ResourceLocation getCurrentBiome() {
        return this.currentBiome;
    }

    /** Ticks spent in the current biome so far (debug readout). */
    public int getDwellTicks() {
        return this.dwellTicks;
    }

    /** The biomes already spoken about, mapped to the game time of that line. */
    public VisitLog getVisited() {
        return this.visited;
    }

    /** Writes the visit log into the companion's {@code Speech} tag. */
    public void save(CompoundTag tag) {
        tag.put(TAG_BIOMES, this.visited.save());
    }

    /**
     * Reads the visit log back. The current biome and the dwell counter are deliberately not
     * restored: they are recomputed on the first tick, and a companion that loads inside the biome
     * it was already standing in simply starts its stay over.
     */
    public void load(CompoundTag tag) {
        this.visited.load(tag.getList(TAG_BIOMES, VisitLog.listType()));
        this.currentBiome = null;
        this.dwellTicks = 0;
        this.offered = false;
    }
}
