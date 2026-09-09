package com.aikostar.companion.item;

import com.aikostar.companion.Companion;
import com.aikostar.companion.bind.JesterBind;
import com.aikostar.companion.client.ClientHooks;
import com.aikostar.companion.entity.SummonScene;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MoverType;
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
     * Marks a stack that a player actually threw, and counts the ticks it has been falling.
     * Namespaced so it cannot collide with another mod writing into the same stack tag.
     */
    private static final String TAG_TOSSED = "companion:Tossed";

    /**
     * How long the mask may fall before it summons where it is, landed or not. Deep water and the
     * void never set {@code onGround}, and without this cap the summon would simply never happen.
     */
    private static final int FALL_LIMIT_TICKS = 100;

    /** Gravity per tick, the same value {@code ItemEntity.tick()} applies. */
    private static final double GRAVITY = 0.04D;

    /** Air drag per tick, the same value {@code ItemEntity.tick()} applies. */
    private static final double DRAG = 0.98D;

    /** Pick-up delay rewritten every tick so nobody can catch the mask on the way down. */
    private static final int PICKUP_LOCK = 32767;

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
     * The fall, and the cue that opens the scene, run from the first line of {@code
     * ItemEntity.tick()} every tick the mask is in the world.
     *
     * <p>Landing no longer summons anything by itself: it hands the mask over to
     * {@link SummonScene}, which spends the next three seconds staging the arrival and discards the
     * mask when the Jester is born.</p>
     *
     * <p><b>Returning {@code true} skips the rest of {@code ItemEntity.tick()}</b> — so the mask
     * does not burn, does not despawn and cannot be picked up. It also skips the physics, which is
     * why the fall has to be applied by hand here, with the numbers vanilla would have used. That
     * same skip is why the counter lives in the stack tag rather than in {@code entity.getAge()}:
     * the age is incremented at the bottom of the tick this return jumps over.
     *
     * <p>The counter is written straight into the stack's tag rather than through {@code setItem},
     * which means the synched data is never marked dirty and the fall costs no packets.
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

        // The scene has already opened on this mask: it is the scene's prop now, and the scene is
        // what discards it, at the moment the Jester is born. Until then the tick stays skipped, so
        // it lies there whole and untouchable. Answered before the bind gate below, because the
        // bind is set mid-scene and that gate would otherwise hand the mask back mid-take.
        if (SummonScene.isRunning(owner)) {
            protect(entity);
            return true;
        }

        // Already has a Jester: the mask is inert. The mark is dropped so the stack goes back to
        // being an ordinary item, and the normal tick resumes — it falls, and it can be picked up.
        if (JesterBind.isBound(owner)) {
            tag.remove(TAG_TOSSED);
            return false;
        }

        protect(entity);

        int ticks = tag.getInt(TAG_TOSSED);
        if (entity.onGround() || ticks >= FALL_LIMIT_TICKS) {
            SummonScene.begin(level, entity, owner);
            return true;
        }

        tag.putInt(TAG_TOSSED, ticks + 1);
        fall(level, entity);
        return true;
    }

    /**
     * One tick of the fall vanilla would have run — gravity, the move itself, then drag — so that
     * the mask drops like any other dropped item even though its own tick never happens.
     */
    private static void fall(ServerLevel level, ItemEntity entity) {
        entity.setDeltaMovement(entity.getDeltaMovement().add(0.0D, -GRAVITY, 0.0D));
        entity.move(MoverType.SELF, entity.getDeltaMovement());

        double friction = DRAG;
        if (entity.onGround()) {
            BlockPos below = BlockPos.containing(entity.getX(), entity.getY() - 1.0D, entity.getZ());
            friction = level.getBlockState(below).getFriction(level, below, entity) * DRAG;
        }

        entity.setDeltaMovement(entity.getDeltaMovement().multiply(friction, DRAG, friction));

        if (entity.onGround()) {
            Vec3 movement = entity.getDeltaMovement();
            if (movement.y < 0.0D) {
                entity.setDeltaMovement(movement.multiply(1.0D, -0.5D, 1.0D));
            }
        }
    }

    /**
     * Keeps the mask untouchable for as long as it is still an actor: no burning, no explosion, no
     * despawning and no catching it on the way down.
     *
     * <p>Re-applied every tick, and for the whole scene and not only for the fall: between the
     * landing and the birth the mask lies on the ground in plain sight, and a hopper or a passing
     * creeper taking it there would cost the player their one and only summon.
     */
    private static void protect(ItemEntity entity) {
        entity.setNoGravity(false);
        entity.setInvulnerable(true);
        entity.setPickUpDelay(PICKUP_LOCK);
        entity.clearFire();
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
