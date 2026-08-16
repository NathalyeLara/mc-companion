package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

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

    /** The id of the biome under the companion, or null when it cannot be resolved. */
    private ResourceLocation currentBiomeId() {
        Holder<Biome> holder = this.companion.level().getBiome(this.companion.blockPosition());
        return holder.unwrapKey().map(key -> key.location()).orElse(null);
    }

    /**
     * A name for the prompt: the translated biome name when the server has one, otherwise the id
     * path with its underscores opened up. Either way the model reads {@code "snowy taiga"} and
     * never {@code "biome.minecraft.snowy_taiga"}.
     */
    private static String readableName(ResourceLocation biome) {
        String key = "biome." + biome.getNamespace() + "." + biome.getPath();
        if (Language.getInstance().has(key)) {
            return Language.getInstance().getOrDefault(key);
        }
        return biome.getPath().replace('_', ' ');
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
