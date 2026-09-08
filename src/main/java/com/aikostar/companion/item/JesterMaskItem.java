package com.aikostar.companion.item;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.client.ClientHooks;
import com.aikostar.companion.entity.CompanionEntity;
import com.aikostar.companion.registry.ModEntities;
import com.aikostar.companion.registry.ModItems;
import com.aikostar.companion.registry.ModParticles;
import com.aikostar.companion.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Jester Mask: thrown on the ground with <b>Q</b>, it summons the Jester once per player, for
 * good. After that it is a dead item.
 *
 * <p><b>Only a deliberate throw counts.</b> Death, a hopper, a dispenser and a broken block all
 * produce the same {@link ItemEntity} with the same thrower filled in, so the item lying on the
 * ground cannot tell you how it got there. {@link ItemTossEvent} can: it fires only when the player
 * presses Q. So the throw marks the stack with {@link #TAG_TOSSED}, the mark travels inside the
 * stack the {@code ItemEntity} carries, and {@link #onEntityItemUpdate} refuses to do anything
 * without it. Without that gate, dying in lava with the mask in your pocket would summon the Jester
 * into the lava and burn your one and only summon.
 *
 * <p>The class doubles as its own Forge event subscriber so that the mark and the thing it gates
 * stay in one file — the two halves are meaningless apart.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class JesterMaskItem extends Item {
    /**
     * Marks a stack that a player actually threw, and counts the ritual ticks it has served.
     * Namespaced so it cannot collide with another mod writing into the same stack tag.
     */
    private static final String TAG_TOSSED = "companion:Tossed";

    /** How long the mask hangs in the air before the Jester steps out of it. */
    private static final int RITUAL_TICKS = 40;

    /** Particles per tick of the ritual. */
    private static final int RITUAL_PARTICLES = 4;

    public JesterMaskItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    /**
     * Marks the thrown stack. Cheap and unconditional on purpose: the mark alone summons nothing,
     * it only makes the item eligible, and every other check still runs on the ground.
     */
    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        ItemStack stack = event.getEntity().getItem();
        if (stack.getItem() instanceof JesterMaskItem) {
            stack.getOrCreateTag().putInt(TAG_TOSSED, 0);
        }
    }

    /**
     * The ritual and the summon, run from the first line of {@code ItemEntity.tick()} every tick the
     * mask lies in the world.
     *
     * <p><b>Returning {@code true} freezes the item completely</b> — it skips the rest of
     * {@code ItemEntity.tick()}, so the mask does not fall, does not burn, does not despawn and
     * cannot be picked up mid-ritual. That same skip is why the ritual counter lives in the stack
     * tag rather than in {@code entity.getAge()}: the age is incremented at the bottom of the tick
     * this return jumps over, so it would sit at its starting value forever and the ritual would
     * never end.
     *
     * <p>The counter is written straight into the stack's tag rather than through {@code setItem},
     * which means the synched data is never marked dirty and the forty ticks cost no packets.
     *
     * @return whether to skip the rest of the item's tick
     */
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_TOSSED)) {
            return false;
        }

        // getOwner() resolves the thrower Player.drop() filled in. Null while the thrower is
        // offline or in another dimension, in which case the mask just waits on the ground.
        if (!(entity.getOwner() instanceof ServerPlayer owner)) {
            return false;
        }

        // Already has a Jester: the mask is inert. The mark is dropped so the stack goes back to
        // being an ordinary item, and the normal tick resumes — it falls, and it can be picked up.
        if (JesterBind.isBound(owner)) {
            tag.remove(TAG_TOSSED);
            return false;
        }

        int ticks = tag.getInt(TAG_TOSSED);
        if (ticks < RITUAL_TICKS) {
            tag.putInt(TAG_TOSSED, ticks + 1);
            hover(level, entity, ticks);
            return true;
        }

        summon(level, entity, owner);
        return true;
    }

    /** The mask hanging still in the air, throwing sparks, with one bell at the start. */
    private static void hover(ServerLevel level, ItemEntity entity, int ticks) {
        entity.setDeltaMovement(Vec3.ZERO);
        entity.setNoGravity(true);

        if (ticks == 0) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        }

        level.sendParticles(ModParticles.STAR.get(), entity.getX(), entity.getY() + 0.3D, entity.getZ(),
                RITUAL_PARTICLES, 0.3D, 0.3D, 0.3D, 0.0D);
    }

    /** The Jester steps out, the player is bound and handed a bell, and the mask is spent. */
    private static void summon(ServerLevel level, ItemEntity entity, ServerPlayer owner) {
        CompanionEntity companion = ModEntities.COMPANION.get().create(level);
        if (companion == null) {
            return;
        }

        companion.moveTo(entity.getX(), entity.getY(), entity.getZ(),
                owner.getYRot(), 0.0F);
        companion.setOwner(owner.getUUID());
        companion.finalizeSpawn(level, level.getCurrentDifficultyAt(entity.blockPosition()),
                MobSpawnType.TRIGGERED, null, null);
        level.addFreshEntity(companion);

        JesterBind.bind(owner);

        ItemStack bell = new ItemStack(ModItems.SMALL_BELL.get());
        if (!owner.getInventory().add(bell)) {
            owner.drop(bell, false);
        }

        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                ModSounds.BELL.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ModParticles.HEART.get(), entity.getX(), entity.getY() + 0.5D, entity.getZ(),
                12, 0.4D, 0.4D, 0.4D, 0.0D);

        entity.discard();
    }

    /**
     * Says whether the mask is still worth throwing.
     *
     * <p>The flag lives in the server's copy of the player NBT and the tooltip runs on the client,
     * so the answer comes from the cache {@code BondPacket} fills. Read through {@link DistExecutor}
     * rather than by naming the client class here: this item class is loaded on a dedicated server
     * too.
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        boolean bound = Boolean.TRUE.equals(DistExecutor.unsafeCallWhenOn(
                Dist.CLIENT, () -> ClientHooks::isJesterBound));

        tooltip.add(Component.translatable(bound
                ? "item.companion.jester_spawner.description_bound"
                : "item.companion.jester_spawner.description_0"));
    }
}
