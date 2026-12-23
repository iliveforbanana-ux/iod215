package com.nightstalker;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

public class StalkerEntity extends HostileEntity {
    public static final int CALM = 0, STARE = 1, CHASE = 2, BREAK = 3;
    private static final TrackedData<Integer> STATE =
            DataTracker.registerData(StalkerEntity.class, TrackedDataHandlerRegistry.INTEGER);

    // Плавные переходы между анимациями (используются только на клиенте)
    public float chase, prevChase, stare, prevStare, smash, prevSmash;
    private boolean enraged;
    private int stareTicks;

    public StalkerEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 20;
    }

    public static DefaultAttributeContainer.Builder createStalkerAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 80)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0);
    }

    public static boolean canStalkerSpawn(EntityType<StalkerEntity> type, ServerWorldAccess world,
                                          SpawnReason reason, BlockPos pos, Random random) {
        return world.toServerWorld().isNight()
                && world.isSkyVisible(pos)
                && HostileEntity.canSpawnInDark(type, world, reason, pos, random)
                && world.toServerWorld().getEntitiesByType(type, e -> true).isEmpty(); // только один на мир
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(STATE, CALM);
    }

    public int getState() { return dataTracker.get(STATE); }
    public void setState(int state) { dataTracker.set(STATE, state); }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new StareGoal());
        goalSelector.add(2, new BreakWallGoal(this));
        goalSelector.add(3, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.55));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 32));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        // false = чует игрока даже сквозь стены
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, false));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            int s = getState();
            prevChase = chase; prevStare = stare; prevSmash = smash;
            chase += ((s == CHASE ? 1 : 0) - chase) * 0.15f;
            stare += ((s == STARE ? 1 : 0) - stare) * 0.08f;
            smash += ((s == BREAK ? 1 : 0) - smash) * 0.2f;
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        PlayerEntity player = getTarget() instanceof PlayerEntity p ? p : null;

        if (getTarget() == null) {
            enraged = false;
            stareTicks = 0;
            setState(CALM);
            // Днём под открытым небом растворяется в дыму
            if (age > 100 && !hasCustomName() && getWorld().isDay()
                    && getWorld().isSkyVisible(getBlockPos()) && random.nextInt(100) == 0) {
                ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.LARGE_SMOKE,
                        getX(), getY() + 1.5, getZ(), 40, 0.3, 1.0, 0.3, 0.02);
                discard();
            }
            return;
        }

        if (getState() != STARE && getState() != BREAK) setState(CHASE);

        if (player != null) {
            double dist = distanceTo(player);
            if (dist < 14 && age % 40 == 0) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 70, 0, false, false), this);
            }
            int beat = dist < 8 ? 15 : 30;
            if (dist < 24 && age % beat == 0) {
                player.playSound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.5f, 1.0f);
                playSound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1.5f, 0.8f);
            }
        }
    }

    private boolean isWatchedBy(PlayerEntity player) {
        Vec3d toMe = getEyePos().subtract(player.getEyePos()).normalize();
        return player.getRotationVec(1.0f).normalize().dotProduct(toMe) > 0.93 && player.canSee(this);
    }

    private void enrage() {
        if (enraged) return;
        enraged = true;
        setState(CHASE);
        playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 3.0f, 0.5f);
        playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.5f, 1.3f);
    }

    /** Замирает и смотрит на игрока, наклонив голову, затем срывается с места. */
    private class StareGoal extends Goal {
        StareGoal() {
            setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            if (enraged || !(getTarget() instanceof PlayerEntity p)) return false;
            if (distanceTo(p) > 10 && isWatchedBy(p)) return true;
            enrage();
            return false;
        }

        @Override
        public boolean shouldContinue() {
            return !enraged && getTarget() != null && stareTicks < 100
                    && distanceTo(getTarget()) > 10 && hurtTime == 0;
        }

        @Override
        public void start() {
            stareTicks = 0;
            getNavigation().stop();
            setState(STARE);
            playSound(SoundEvents.ENTITY_ENDERMAN_STARE, 1.0f, 0.5f);
        }

        @Override
        public void tick() {
            stareTicks++;
            if (getTarget() != null) getLookControl().lookAt(getTarget(), 30, 30);
        }

        @Override
        public void stop() {
            if (getTarget() != null) enrage();
        }

        @Override
        public boolean shouldRunEveryTick() { return true; }
    }

    @Override
    public boolean tryAttack(Entity target) {
        swingHand(net.minecraft.util.Hand.MAIN_HAND);
        return super.tryAttack(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getState() == CHASE ? SoundEvents.ENTITY_WARDEN_AGITATED : SoundEvents.AMBIENT_CAVE.value();
    }

    @Override
    public int getMinAmbientSoundChance() { return 140; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_WARDEN_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_WARDEN_DEATH; }

    @Override
    public float getSoundPitch() { return MathHelper.nextBetween(random, 0.5f, 0.7f); }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.ENTITY_SKELETON_STEP, 0.7f, 0.5f);
    }
}
