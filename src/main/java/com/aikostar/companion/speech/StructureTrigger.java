package com.aikostar.companion.speech;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Objects;

/**
 * Watches for the companion walking into a world-generated structure — a village, a nether
 * fortress, a mansion, an ancient city — and offers it to the event log.
 *
 * <p>Structures from other mods come along for free: nothing here is hardcoded to vanilla, it all
 * goes through the structure registry. Things the <em>player</em> built are out of scope; there is
 * no API for them, only expensive guesswork (see {@code planos/fala-reativa/backlog.md}).
 *
 * <p>Unlike the biome trigger there is no dwell timer. Walking into a structure is already a more
 * deliberate act than drifting across a biome border, and the two-second check interval is enough
 * to swallow a corner clipped on the way past.
 */
public class StructureTrigger {
    /**
     * How often the structure under the companion is looked up. This is the most expensive of the
     * three triggers — it reads chunk structure references and then walks the pieces — so it stays
     * well off the raw tick.
     */
    private static final int CHECK_INTERVAL = 40;

    /**
     * Offset inside {@link #CHECK_INTERVAL} so this check never lands on the same tick as the
     * biome one, which runs every 20 ticks starting at zero.
     */
    private static final int CHECK_PHASE = 10;

    /** NBT key of the structure visit log inside the companion's {@code Speech} tag. */
    private static final String TAG_STRUCTURES = "Structures";

    private final CompanionEntity companion;

    /** The structures already spoken about, with the game time of each line. Persisted. */
    private final VisitLog visited = new VisitLog();

    /** The structure the companion is standing in, or null when it is out in the open. */
    private ResourceLocation currentStructure;

    /** Whether this visit to {@link #currentStructure} already had its shot. Reset by leaving. */
    private boolean offered;

    public StructureTrigger(CompanionEntity companion) {
        this.companion = companion;
    }

    /** Looks the structure up on its interval and offers the event on arrival. Server side only. */
    public void tick() {
        if (!(this.companion.level() instanceof ServerLevel level)) {
            return;
        }
        if (this.companion.tickCount % CHECK_INTERVAL != CHECK_PHASE) {
            return;
        }

        ResourceLocation structure = structureAt(level, this.companion.blockPosition());
        if (!Objects.equals(structure, this.currentStructure)) {
            this.currentStructure = structure;
            this.offered = false;
        }

        // Leaving is not an event, and neither is still being where we already were.
        if (structure == null || this.offered) {
            return;
        }

        // Held back rather than spent while the log cannot take it: no owner around, a call still
        // out, a cooldown running. All three pass on their own, and this same visit is still worth
        // a line when they do.
        if (!this.companion.getEventLog().isReady()) {
            return;
        }

        this.offered = true;
        this.tryOffer(structure);
    }

    /**
     * Runs the freshness filter and hands the event over.
     *
     * <p>As with biomes, the timestamp is written only when the log accepts the event. Stamping it
     * at trigger time would lock a structure out for half an hour over a line that the 2-in-5 quota
     * swallowed and the player never saw.
     */
    private void tryOffer(ResourceLocation structure) {
        long now = this.companion.level().getGameTime();
        if (!this.visited.isDue(structure, now, Config.structureRevisitTicks)) {
            return;
        }

        boolean firstVisit = this.visited.isFirstVisit(structure);
        SpeechEvent event = SpeechEvent.structure(readableName(structure), firstVisit, now);
        if (this.companion.getEventLog().offer(event)) {
            this.visited.markCommented(structure, now);
            CompanionSpeech.fire(this.companion, event);
        }
    }

    /**
     * The id of the structure whose <em>pieces</em> contain {@code pos}, or null when there is
     * none.
     *
     * <p>Testing the pieces and not the overall bounding box is the whole point: a village's box is
     * enormous, and matching on it would have the companion announce it has arrived while it is
     * still eighty blocks from the nearest house.
     *
     * <p>When several structures overlap the lowest id wins, purely so that the same spot always
     * produces the same answer instead of following the iteration order of a hash map.
     */
    private static ResourceLocation structureAt(ServerLevel level, BlockPos pos) {
        StructureManager manager = level.structureManager();
        if (!manager.hasAnyStructureAt(pos)) {
            return null;
        }

        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        ResourceLocation best = null;
        for (Structure structure : manager.getAllStructuresAt(pos).keySet()) {
            ResourceLocation id = registry.getKey(structure);
            if (id == null || (best != null && best.compareTo(id) <= 0)) {
                continue;
            }
            StructureStart start = manager.getStructureWithPieceAt(pos, structure);
            if (start.isValid()) {
                best = id;
            }
        }
        return best;
    }

    /**
     * A name for the prompt: the translated structure name when the server has one, otherwise the
     * id path with its underscores opened up. Either way the model reads {@code "ancient city"} and
     * never {@code "minecraft:ancient_city"}.
     */
    private static String readableName(ResourceLocation structure) {
        String key = "structure." + structure.getNamespace() + "." + structure.getPath();
        if (Language.getInstance().has(key)) {
            return Language.getInstance().getOrDefault(key);
        }
        return structure.getPath().replace('_', ' ');
    }

    /** The structure the companion is currently inside, or null when it is out in the open. */
    public ResourceLocation getCurrentStructure() {
        return this.currentStructure;
    }

    /** The structures already spoken about, mapped to the game time of that line. */
    public VisitLog getVisited() {
        return this.visited;
    }

    /** Writes the visit log into the companion's {@code Speech} tag. */
    public void save(CompoundTag tag) {
        tag.put(TAG_STRUCTURES, this.visited.save());
    }

    /**
     * Reads the visit log back. The structure the companion is standing in is not restored: the
     * first check recomputes it, and a companion that loads inside a structure it had already been
     * offered simply gets one more shot, which the visit log then filters.
     */
    public void load(CompoundTag tag) {
        this.visited.load(tag.getList(TAG_STRUCTURES, VisitLog.listType()));
        this.currentStructure = null;
        this.offered = false;
    }
}
