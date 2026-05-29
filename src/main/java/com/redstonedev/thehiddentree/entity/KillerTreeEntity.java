package com.redstonedev.thehiddentree.entity;

import com.redstonedev.thehiddentree.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib3.core.AnimationState;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.builder.ILoopType.EDefaultLoopTypes;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;
import software.bernie.geckolib3.util.GeckoLibUtil;

public class KillerTreeEntity extends Monster implements IAnimatable {

    private static final EntityDataAccessor<Boolean> DATA_CLIMBING =
            SynchedEntityData.defineId(KillerTreeEntity.class, EntityDataSerializers.BOOLEAN);

    private static final double SPEED_RUN = 0.34D; // only runs, never walks

    private final AnimationFactory factory = GeckoLibUtil.createFactory(this);
    private int blockBreakCooldown = 20;
    private boolean clientChaseSoundStarted = false;

    public KillerTreeEntity(EntityType<? extends KillerTreeEntity> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 0;
        this.maxUpStep = 1.0F;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, SPEED_RUN)
                .add(Attributes.FOLLOW_RANGE, 96.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CLIMBING, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 96.0F, 1.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1,
                new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isClimbing() { return this.entityData.get(DATA_CLIMBING); }
    public void setClimbing(boolean c) { this.entityData.set(DATA_CLIMBING, c); }

    @Override public boolean onClimbable() { return this.isClimbing(); }

    @Override
    public void tick() {
        super.tick();
        if (this.level.isClientSide) {
            if (!clientChaseSoundStarted) {
                clientChaseSoundStarted = true;
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(
                        net.minecraftforge.api.distmarker.Dist.CLIENT,
                        () -> () -> com.redstonedev.thehiddentree.client.sound.ClientChaseSoundStarter.start(this));
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide) return;

        this.setClimbing(this.horizontalCollision);
        if (blockBreakCooldown > 0) blockBreakCooldown--;

        // Breaks blocks while pursuing.
        if (blockBreakCooldown <= 0 && this.horizontalCollision && !isClimbing()) {
            tryBreakBlocks();
            blockBreakCooldown = 20 + this.random.nextInt(15);
        }
    }

    private void tryBreakBlocks() {
        BlockPos center = this.blockPosition();
        BlockPos target = null;
        scan:
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (canBreak(p)) { target = p; break scan; }
                }
            }
        }
        if (target != null) this.level.destroyBlock(target, true, this);
    }

    private boolean canBreak(BlockPos pos) {
        BlockState bs = this.level.getBlockState(pos);
        if (bs.isAir()) return false;
        if (bs.getDestroySpeed(this.level, pos) < 0) return false;
        Block b = bs.getBlock();
        return b != Blocks.BEDROCK && b != Blocks.BARRIER && b != Blocks.COMMAND_BLOCK
                && b != Blocks.STRUCTURE_BLOCK && b != Blocks.JIGSAW && b != Blocks.LIGHT
                && b != Blocks.END_PORTAL_FRAME && b != Blocks.END_PORTAL
                && b != Blocks.NETHER_PORTAL && b != Blocks.VOID_AIR;
    }

    // === Attack - throw target into the air ===================================

    @Override
    public boolean doHurtTarget(Entity target) {
        this.swing(InteractionHand.MAIN_HAND);
        boolean ok = super.doHurtTarget(target);
        if (ok) {
            // Throw the entity into the air - not very high.
            Vec3 d = target.getDeltaMovement();
            target.setDeltaMovement(d.x, 0.65D, d.z);
            target.hurtMarked = true; // sync the velocity to the client
            if (target instanceof Player && !target.isAlive()) {
                stopChaseThemeForNearbyPlayers();
                this.discard(); // despawn after killing a player
            }
        }
        return ok;
    }

    // === Animations ===========================================================

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "loco", 3, this::locoPredicate));
        data.addAnimationController(new AnimationController<>(this, "attack", 0, this::attackPredicate));
    }

    private <E extends IAnimatable> PlayState locoPredicate(AnimationEvent<E> event) {
        // It only runs - always play the run animation (it's effectively always moving/chasing).
        event.getController().setAnimation(
                new AnimationBuilder().loop("animation.the_killer_tree.run"));
        return PlayState.CONTINUE;
    }

    private <E extends IAnimatable> PlayState attackPredicate(AnimationEvent<E> event) {
        AnimationController<?> controller = event.getController();
        if (this.swinging && controller.getAnimationState() == AnimationState.Stopped) {
            controller.markNeedsReload();
            controller.setAnimation(new AnimationBuilder()
                    .addAnimation("animation.the_killer_tree.attack", EDefaultLoopTypes.PLAY_ONCE));
            this.swinging = false;
        }
        return PlayState.CONTINUE;
    }

    @Override public AnimationFactory getFactory() { return factory; }

    // === Sounds ===============================================================

    @Override protected float getSoundVolume() { return 1.0F; }

    private void stopChaseThemeForNearbyPlayers() {
        if (!(this.level instanceof ServerLevel)) return;
        ServerLevel sl = (ServerLevel) this.level;
        ResourceLocation sound = ModSounds.CHASE_THEME.get().getLocation();
        ClientboundStopSoundPacket pkt = new ClientboundStopSoundPacket(sound, SoundSource.HOSTILE);
        for (ServerPlayer sp : sl.players()) {
            if (sp.distanceToSqr(this) < 96.0D * 96.0D) sp.connection.send(pkt);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        stopChaseThemeForNearbyPlayers();
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }
}
