package com.aikostar.companion.entity;

import com.aikostar.companion.Config;
import com.aikostar.companion.entity.goal.ApproachOwnerGoal;
import com.aikostar.companion.entity.goal.AvoidDangerGoal;
import com.aikostar.companion.entity.goal.FollowOwnerGoal;
import com.aikostar.companion.entity.goal.InvestigateGoal;
import com.aikostar.companion.entity.goal.PickupItemGoal;
import com.aikostar.companion.entity.goal.WanderWhenBoredGoal;
import com.aikostar.companion.gift.GiftReaction;
import com.aikostar.companion.memory.MemoryLog;
import com.aikostar.companion.memory.MemoryTriggers;
import com.aikostar.companion.mood.MoodState;
import com.aikostar.companion.sound.IdleSounds;
import com.aikostar.companion.speech.BiomeTrigger;
import com.aikostar.companion.speech.CompanionEventLog;
import com.aikostar.companion.speech.Dialogue;
import com.aikostar.companion.speech.CompanionSpeech;
import com.aikostar.companion.speech.StructureTrigger;
import com.aikostar.companion.speech.SpeechEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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

    /** Particles spawned around the companion when it reacts to a gift. */
    private static final int GIFT_PARTICLE_COUNT = 7;

    /** Seconds a happy companion leaves between two spontaneous trips back to its owner. */
    private static final int HAPPY_APPROACH_COOLDOWN = 6 * 20;

    private static final String TAG_OWNER = "Owner";
    private static final String TAG_MOOD = "Mood";
    private static final String TAG_MEMORIES = "Memories";
    private static final String TAG_TRIGGERS = "MemoryTriggers";
    private static final String TAG_SPEECH = "Speech";

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final MoodState mood = new MoodState();
    private final MemoryLog memories = new MemoryLog();
    private final MemoryTriggers memoryTriggers = new MemoryTriggers(this);
    private final CompanionEventLog eventLog = new CompanionEventLog(this);
    private final BiomeTrigger biomeTrigger = new BiomeTrigger(this);
    private final StructureTrigger structureTrigger = new StructureTrigger(this);
    private final IdleSounds idleSounds = new IdleSounds(this);

    /** UUID of the player who activated this companion; null until it is activated. */
    private UUID ownerUUID;

    /**
     * The line this companion is currently waiting on an answer to, or null when it is not.
     * Deliberately absent from NBT: options left hanging across a restart would be answering a
     * moment that has long since passed.
     */
    private Dialogue dialogue;

    public CompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // Fear outranks following and fetching: a scared companion runs first and catches up later.
        this.goalSelector.addGoal(1, new AvoidDangerGoal(this, 8.0F, 1.3D, 1.6D));
        // A happy companion closes in before the plain follow goal would ever bother.
        this.goalSelector.addGoal(2, new ApproachOwnerGoal(this, 1.1D, 2.0F, 5.0F, HAPPY_APPROACH_COOLDOWN));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2D, 4.0F, 12.0F));
        this.goalSelector.addGoal(4, new PickupItemGoal(this, 1.0D));
        // Curiosity outranks both kinds of wandering: it has somewhere in mind, they do not.
        this.goalSelector.addGoal(5, new InvestigateGoal(this, 1.0D, 8, 200, 40));
        // Boredom outranks the idle stroll: same wandering, just wider and more often.
        this.goalSelector.addGoal(6, new WanderWhenBoredGoal(this, 1.0D, 60, 16.0F, 16));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    /**
     * Never despawns. A companion carries its owner, mood and memories in NBT, and the goals
     * that send it off alone (boredom, curiosity) are exactly the ones that would otherwise
     * walk it far enough from every player for vanilla to delete it.
     */
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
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

    /**
     * Whether the owner is online, alive, in this same level and within
     * {@link Config#memoryProximityRadius} right now. Shared by everything that only makes sense
     * while the owner is actually around: memory timers and reactive speech alike.
     */
    public boolean isOwnerNear() {
        LivingEntity owner = this.getOwner();
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            return false;
        }
        if (owner.level() != this.level()) {
            return false;
        }

        double radius = Config.memoryProximityRadius;
        return this.distanceToSqr(owner) <= radius * radius;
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

    /** The recent world events this companion may speak about. */
    public CompanionEventLog getEventLog() {
        return this.eventLog;
    }

    /**
     * The dialogue this companion is waiting on an answer to, or null when it is waiting on none.
     *
     * <p>One at a time, and never persisted: a dialogue hanging across a restart would be asking
     * the player to answer a moment that is hours gone. It also drops itself here the first time it
     * is asked for past its deadline, so a dead dialogue neither answers clicks nor keeps blocking
     * the next trigger — the deadline is checked where the dialogue is read rather than counted
     * down in the tick, because there is nothing to do about it in between.
     */
    public Dialogue getDialogue() {
        if (this.dialogue != null && this.dialogue.isExpired(this.level().getGameTime())) {
            this.dialogue = null;
        }
        return this.dialogue;
    }

    /** Whether an answer is still on the table. */
    public boolean hasOpenDialogue() {
        return this.getDialogue() != null;
    }

    /** Puts a dialogue on the table, or takes it off again with null once it has been answered. */
    public void setDialogue(Dialogue dialogue) {
        this.dialogue = dialogue;
    }

    /** Watches the biome under the companion for something worth commenting on. */
    public BiomeTrigger getBiomeTrigger() {
        return this.biomeTrigger;
    }

    /**
     * The idle body sounds this companion makes on its own. Kept per companion because the group
     * cooldowns are its own; nothing here is persisted.
     */
    public IdleSounds getIdleSounds() {
        return this.idleSounds;
    }

    /** Watches for the companion walking into a world-generated structure. */
    public StructureTrigger getStructureTrigger() {
        return this.structureTrigger;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.mood.tick();
            this.memories.tick();
            this.memoryTriggers.tick();
            this.eventLog.tick();
            this.biomeTrigger.tick();
            this.structureTrigger.tick();
            this.idleSounds.tick();
        }
    }

    /**
     * Right-clicking with an item in hand is a gift: the item is taken from the player and the
     * companion reacts to it (see {@link com.aikostar.companion.gift.GiftTable}). Only the owner
     * may give gifts; an unbound companion accepts them from anyone.
     */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || !this.acceptsGiftsFrom(player)) {
            return super.mobInteract(player, hand);
        }

        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }

        GiftReaction reaction = this.memoryTriggers.onGift(stack);
        if (reaction == null) {
            return InteractionResult.CONSUME;
        }

        // On top of the mood and the memory, the gift is offered as something to speak about. The
        // log runs its own gates and may drop it.
        SpeechEvent gift = SpeechEvent.gift(stack, reaction, this.level().getGameTime());
        boolean speaks = this.eventLog.offer(gift);

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        this.showGiftReaction(reaction);

        // Fired last so the prompt's world context describes the hand that has already given the
        // item away, rather than one still holding it.
        if (speaks) {
            CompanionSpeech.fire(this, gift);
        }
        return InteractionResult.CONSUME;
    }

    /** Whether {@code player} is allowed to hand this companion gifts. */
    private boolean acceptsGiftsFrom(Player player) {
        return this.ownerUUID == null || this.ownerUUID.equals(player.getUUID());
    }

    /** The only feedback the player gets: particles saying how the gift went down. */
    private void showGiftReaction(GiftReaction reaction) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }

        ParticleOptions particle = reaction.isPositive()
                ? ParticleTypes.HAPPY_VILLAGER
                : reaction.isNegative() ? ParticleTypes.ANGRY_VILLAGER : ParticleTypes.SMOKE;
        level.sendParticles(particle, this.getX(), this.getEyeY(), this.getZ(),
                GIFT_PARTICLE_COUNT, 0.3D, 0.3D, 0.3D, 0.0D);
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

        // One tag for the whole speech system: the quota bag and cooldown from the log, plus the
        // visit log of each place trigger.
        CompoundTag speechTag = new CompoundTag();
        this.eventLog.save(speechTag);
        this.biomeTrigger.save(speechTag);
        this.structureTrigger.save(speechTag);
        tag.put(TAG_SPEECH, speechTag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.ownerUUID = tag.hasUUID(TAG_OWNER) ? tag.getUUID(TAG_OWNER) : null;
        this.mood.load(tag.getCompound(TAG_MOOD));
        this.memories.load(tag.getCompound(TAG_MEMORIES));
        this.memoryTriggers.load(tag.getCompound(TAG_TRIGGERS));

        // A world saved before this system existed has no Speech tag; getCompound hands back an
        // empty one and every load below simply starts from zero.
        CompoundTag speechTag = tag.getCompound(TAG_SPEECH);
        this.eventLog.load(speechTag);
        this.biomeTrigger.load(speechTag);
        this.structureTrigger.load(speechTag);
    }

    public ItemStack getHeldItem() {
        return this.getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public void setHeldItem(ItemStack stack) {
        this.setItemSlot(EquipmentSlot.MAINHAND, stack);
    }

    /**
     * Whether this companion is willing to pick up the given item off the ground. Ele e curioso, nao
     * ganancioso: qualquer item serve, e de mao cheia ele troca pelo novo em vez de ignorar.
     */
    public boolean wantsToPickUp(ItemStack stack) {
        return true;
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
