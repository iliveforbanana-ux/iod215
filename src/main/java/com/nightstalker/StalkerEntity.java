package com.nightstalker;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.world.GameRules;
import net.minecraft.util.math.Box;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityDimensions;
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
    public static final int CALM = 0, STARE = 1, CHASE = 2, BREAK = 3, SCREAM = 4;
    private static final TrackedData<Integer> STATE =
            DataTracker.registerData(StalkerEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private static final TrackedData<Boolean> CLIMBING =
            DataTracker.registerData(StalkerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    public float crouch, prevCrouch, crawl, prevCrawl, climb, prevClimb;

    // Плавные переходы между анимациями (используются только на клиенте)
    public float chase, prevChase, stare, prevStare, smash, prevSmash, scream, prevScream;
    private int screamCooldown;
    private boolean onWall;
    private int ledgeTicks; // сколько тиков он переваливается через край
    private int vanishTimer; // тиков до исчезновения после скримера
    private boolean enraged;
    private int stareTicks;

    public StalkerEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 100;
    }

    public static DefaultAttributeContainer.Builder createStalkerAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 300)
                .add(EntityAttributes.GENERIC_ARMOR, 10)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 16)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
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
        builder.add(CLIMBING, false);
    }

    public int getState() { return dataTracker.get(STATE); }
    public void setState(int state) { dataTracker.set(STATE, state); }

    @Override
    protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(0, new ScreamGoal());
        goalSelector.add(1, new StareGoal());
        goalSelector.add(2, new BreakWallGoal(this));
        goalSelector.add(3, new MeleeAttackGoal(this, 1.3, true));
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
            prevChase = chase; prevStare = stare; prevSmash = smash; prevScream = scream;
            prevCrouch = crouch; prevCrawl = crawl; prevClimb = climb;
            crouch += ((getPose() == EntityPose.CROUCHING ? 1 : 0) - crouch) * 0.3f;
            crawl += ((getPose() == EntityPose.SWIMMING ? 1 : 0) - crawl) * 0.3f;
            climb += ((dataTracker.get(CLIMBING) ? 1 : 0) - climb) * 0.3f;
            scream += ((s == SCREAM ? 1 : 0) - scream) * 0.45f;
            chase += ((s == CHASE ? 1 : 0) - chase) * 0.15f;
            stare += ((s == STARE ? 1 : 0) - stare) * 0.08f;
            smash += ((s == BREAK ? 1 : 0) - smash) * 0.2f;
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (screamCooldown > 0) screamCooldown--;
        if (vanishTimer > 0 && --vanishTimer == 0) {
            ((ServerWorld) getWorld()).spawnParticles(ParticleTypes.LARGE_SMOKE,
                    getX(), getY() + 1.5, getZ(), 60, 0.3, 1.0, 0.3, 0.02);
            playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.5f, 0.5f);
            discard();
            return;
        }
        navigateObstacles();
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

        if (getState() != STARE && getState() != BREAK && getState() != SCREAM) setState(CHASE);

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

    /** Пролезает, карабкается и перепрыгивает. */
    private void navigateObstacles() {
        Entity target = getTarget();
        boolean hunting = target != null && (getState() == CHASE || getState() == BREAK);
        Vec3d dir = hunting
                ? target.getPos().subtract(getPos()).multiply(1, 0, 1).normalize()
                : getRotationVector().multiply(1, 0, 1).normalize();

        // Поза по высоте прохода: в полный рост, пригнувшись или ползком
        double here = tallestFit(Vec3d.ZERO);
        double ahead = tallestFit(dir.multiply(0.7));
        double height = here == 0 ? 0.9 : (ahead == 0 ? here : Math.min(here, ahead));
        EntityPose pose = height > 2 ? EntityPose.STANDING
                : height > 1 ? EntityPose.CROUCHING : EntityPose.SWIMMING;
        if (getPose() != pose) setPose(pose);

        // По стене лезет, если игрок выше или стену не сломать
        boolean canBreak = getWorld().getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
        if (hunting && getState() == CHASE && horizontalCollision
                && (target.getY() > getY() + 1.5 || !canBreak)) {
            onWall = true;
            ledgeTicks = 8;
        }
        if (!hunting || getState() != CHASE || target.getY() < getY() - 3) onWall = false;
        dataTracker.set(CLIMBING, onWall);
        if (onWall) {
            // Начав лезть, не отцепляется, пока не перевалится через край
            getNavigation().stop();
            fallDistance = 0;
            if (horizontalCollision) {
                ledgeTicks = 8;
                setVelocity(dir.x * 0.2, 0.25, dir.z * 0.2);
            } else {
                setVelocity(dir.x * 0.25, ledgeTicks > 4 ? 0.3 : 0.0, dir.z * 0.25);
                if (--ledgeTicks <= 0) onWall = false;
            }
            return;
        }

        if (!hunting || getState() != CHASE) return;

        // Нет пути: идёт прямо на игрока
        Path path = getNavigation().getCurrentPath();
        if (getNavigation().isIdle() || path == null) {
            getMoveControl().moveTo(target.getX(), target.getY(), target.getZ(), 1.3);
        }

        // Яма или вода впереди: прыгает через неё
        double dist = distanceTo(target);
        if (isOnGround() && dist > 3 && dist < 16 && target.getY() > getY() - 2) {
            BlockPos edge = BlockPos.ofFloored(getPos().add(dir.multiply(1.2)));
            boolean gap = true;
            for (int down = 1; down <= 3; down++) {
                BlockPos p = edge.down(down);
                if (!getWorld().getBlockState(p).getCollisionShape(getWorld(), p).isEmpty()) gap = false;
            }
            if (gap) setVelocity(dir.x * 0.9, 0.55, dir.z * 0.9);
        }
    }

    private double tallestFit(Vec3d offset) {
        for (double h : new double[]{2.9, 1.8, 0.9}) {
            Box box = new Box(getX() - 0.34, getY() + 0.01, getZ() - 0.34,
                    getX() + 0.34, getY() + h, getZ() + 0.34).offset(offset);
            if (getWorld().isSpaceEmpty(this, box)) return h;
        }
        return 0;
    }

    @Override
    protected EntityDimensions getBaseDimensions(EntityPose pose) {
        if (pose == EntityPose.CROUCHING) return EntityDimensions.changing(0.7f, 1.8f).withEyeHeight(1.55f);
        if (pose == EntityPose.SWIMMING) return EntityDimensions.changing(0.7f, 0.9f).withEyeHeight(0.7f);
        return super.getBaseDimensions(pose);
    }

    @Override
    public boolean isClimbing() {
        return dataTracker.get(CLIMBING);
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

    /** Скример: орёт в лицо, держит игрока, потом даёт шанс убежать. */
    private class ScreamGoal extends Goal {
        private int timer;

        ScreamGoal() {
            setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK));
        }

        @Override
        public boolean canStart() {
            return screamCooldown == 0 && getTarget() instanceof PlayerEntity p
                    && distanceTo(p) < 15 && canSee(p);
        }

        @Override
        public boolean shouldContinue() {
            return timer < 55 && getTarget() != null;
        }

        @Override
        public void start() {
            timer = 0;
            screamCooldown = 900;
            vanishTimer = 700; // 35 секунд // не чаще раза в 45 секунд
            enraged = true;
            getNavigation().stop();
            setState(SCREAM);
            getTarget().addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 35, 6, false, false));
            playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 4.0f, 0.5f);
            playSound(SoundEvents.ENTITY_GHAST_SCREAM, 3.0f, 0.5f);
            playSound(SoundEvents.ENTITY_WARDEN_ROAR, 3.0f, 1.5f);
        }

        @Override
        public void tick() {
            timer++;
            getNavigation().stop();
            if (getTarget() == null) return;
            getLookControl().lookAt(getTarget(), 90, 90);
            double dx = getTarget().getX() - getX();
            double dz = getTarget().getZ() - getZ();
            float yaw = (float) (MathHelper.atan2(dz, dx) * 180 / Math.PI) - 90;
            setYaw(yaw);
            setBodyYaw(yaw);
            if (timer == 35) {
                setState(CHASE);
                getTarget().addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 100, 1, false, false));
            }
        }

        @Override
        public void stop() {
            setState(getTarget() == null ? CALM : CHASE);
        }

        @Override
        public boolean shouldRunEveryTick() { return true; }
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
            return !enraged && getTarget() != null && stareTicks < 60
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
    public int getMinAmbientSoundDelay() { return 140; }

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
