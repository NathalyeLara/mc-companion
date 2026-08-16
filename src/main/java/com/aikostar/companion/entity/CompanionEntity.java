package com.aikostar.companion.entity;

import com.aikostar.companion.entity.goal.FollowOwnerGoal;
import com.aikostar.companion.entity.goal.PickupItemGoal;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.mood.MoodState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class CompanionEntity extends PathfinderMob implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.companion.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.companion.walk");

    private static final String TAG_OWNER = "Owner";
    private static final String TAG_MOOD = "Mood";
    private static final String TAG_MEMORIES = "Memories";
    private static final String TAG_TRIGGERS = "MemoryTriggers";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final MoodState mood = new MoodState();
    private final MemoryLog memories = new MemoryLog();
    private final MemoryTriggers memoryTriggers = new MemoryTriggers(this);

    /** UUID of the player who activated this companion; null until it is activated. */
    private UUID ownerUUID;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowOwnerGoal(this, 1.2D, 4.0F, 12.0F));
        this.goalSelector.addGoal(2, new PickupItemGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    /** The player who owns this companion, or null if it has no owner or the owner is offline. */
    public LivingEntity getOwner() {
        return this.ownerUUID == null ? null : this.level().getPlayerByUUID(this.ownerUUID);
    }

    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    /** Binds this companion to a player. Pass null to unbind it. */
    public void setOwner(UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    public MoodState getMood() {
        return this.mood;
    }

    /** The memorable events this companion still carries. */
    public MemoryLog getMemories() {
        return this.memories;
    }

    /** Watches the world for the events worth remembering. */
    public MemoryTriggers getMemoryTriggers() {
        return this.memoryTriggers;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.mood.tick();
            this.memories.tick();
            this.memoryTriggers.tick();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) {
            this.memoryTriggers.onHurt(source);
        }
        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.ownerUUID != null) {
            tag.putUUID(TAG_OWNER, this.ownerUUID);
        }

        CompoundTag moodTag = new CompoundTag();
        this.mood.save(moodTag);
        tag.put(TAG_MOOD, moodTag);

        CompoundTag memoryTag = new CompoundTag();
        this.memories.save(memoryTag);
        tag.put(TAG_MEMORIES, memoryTag);

        CompoundTag triggerTag = new CompoundTag();
        this.memoryTriggers.save(triggerTag);
        tag.put(TAG_TRIGGERS, triggerTag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ownerUUID = tag.hasUUID(TAG_OWNER) ? tag.getUUID(TAG_OWNER) : null;
        this.mood.load(tag.getCompound(TAG_MOOD));
        this.memories.load(tag.getCompound(TAG_MEMORIES));
        this.memoryTriggers.load(tag.getCompound(TAG_TRIGGERS));
    }

    public ItemStack getHeldItem() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public void setHeldItem(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.MAINHAND, stack);
    }

    /** Whether this companion is willing to pick up the given item off the ground. */
    public boolean wantsToPickUp(ItemStack stack) {
        return this.getHeldItem().isEmpty();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainController));
    }

    private PlayState mainController(AnimationState<CompanionEntity> state) {
        return state.setAndContinue(state.isMoving() ? WALK : IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
