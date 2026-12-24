package com.nightstalker;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

/**
 * Поведение из четырёх фаз: наблюдение, поиск, охота, преследование.
 * update() решает, какая фаза сейчас, а tick() двигает монстра в двух спокойных фазах.
 */
public class BrainGoal extends Goal {
    public enum Phase { WATCH, SEARCH, HUNT, PURSUIT }

    private final StalkerEntity mob;
    private Phase phase = Phase.WATCH;
    private PlayerEntity prey;
    private Vec3d lastKnown, preyOld;
    private int time;       // тиков в текущей фазе
    private int unseen;     // тиков без контакта с игроком
    private int listen;     // сколько ещё стоять и прислушиваться
    private int pounce;
    private boolean moved;  // двигался ли игрок
    private boolean walking; // идёт ли монстр к точке поиска

    public BrainGoal(StalkerEntity mob) {
        this.mob = mob;
        setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    public Phase getPhase() { return phase; }

    public void setPhase(Phase next) {
        if (phase == next) return;
        phase = next;
        time = 0;
        unseen = 0;
        listen = 0;
        mob.getNavigation().stop();
        double speed = next == Phase.PURSUIT ? 0.40 : 0.32;
        mob.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(speed);
        if (next == Phase.HUNT) {
            mob.playSound(SoundEvents.ENTITY_WARDEN_ROAR, 1.5f, 1.3f);
        }
        if (next == Phase.PURSUIT) {
            mob.playSound(SoundEvents.ENTITY_ENDERMAN_SCREAM, 3.0f, 0.5f);
        }
    }

    /** Вызывается каждый тик на сервере. */
    public void update() {
        time++;
        if (prey == null || !prey.isAlive() || prey.isCreative() || prey.isSpectator()
                || mob.squaredDistanceTo(prey) > 64 * 64) {
            prey = mob.getWorld().getClosestPlayer(mob.getX(), mob.getY(), mob.getZ(), 48,
                    EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR);
            preyOld = null;
            lastKnown = null;
            mob.setTarget(null);
            setPhase(Phase.WATCH);
            if (prey == null) return;
        }
        if (time % 10 == 1) {
            moved = preyOld != null && preyOld.squaredDistanceTo(prey.getPos()) > 0.25;
            preyOld = prey.getPos();
        }

        double dist = mob.distanceTo(prey);
        boolean sees = canSpot(dist);
        boolean hears = moved && !prey.isSneaking() && dist < (prey.isSprinting() ? 24 : 10);
        if (sees || hears) {
            lastKnown = prey.getPos();
            unseen = 0;
        } else {
            unseen++;
        }
        LivingEntity attacker = mob.getAttacker();
        if (attacker == prey && (phase == Phase.WATCH || phase == Phase.SEARCH)) setPhase(Phase.HUNT);

        switch (phase) {
            case WATCH -> {
                if (sees && dist < 10) setPhase(Phase.HUNT);
                else if (time > 500 || (hears && dist < 16)) {
                    lastKnown = prey.getPos();
                    setPhase(Phase.SEARCH);
                }
            }
            case SEARCH -> {
                if ((sees && dist < 20) || dist < 3) setPhase(Phase.HUNT);
                else if (time > 900 && unseen > 200) setPhase(Phase.WATCH);
            }
            case HUNT -> {
                if (unseen > 160) setPhase(Phase.SEARCH);
                else if (time > 400 || prey.getHealth() < prey.getMaxHealth() / 2
                        || mob.getHealth() < mob.getMaxHealth() / 2) setPhase(Phase.PURSUIT);
            }
            case PURSUIT -> {
                // Чует игрока всегда; отстаёт, только если тот убежал очень далеко
                lastKnown = prey.getPos();
                if (dist > 48) setPhase(Phase.SEARCH);
                else pounceAt(dist);
            }
        }

        boolean aggressive = phase == Phase.HUNT || phase == Phase.PURSUIT;
        mob.setTarget(aggressive ? prey : null);
    }

    /** Видит только перед собой, крадущегося игрока замечает хуже. */
    private boolean canSpot(double dist) {
        if (dist > (prey.isSneaking() ? 12 : 32) || !mob.canSee(prey)) return false;
        if (phase == Phase.HUNT || phase == Phase.PURSUIT) return true;
        Vec3d to = prey.getPos().subtract(mob.getPos()).normalize();
        return mob.getRotationVector().dotProduct(to) > 0.2;
    }

    private void pounceAt(double dist) {
        if (pounce > 0) {
            pounce--;
        } else if (mob.isOnGround() && dist > 4 && dist < 10 && mob.canSee(prey)) {
            Vec3d dir = prey.getPos().subtract(mob.getPos()).normalize();
            mob.setVelocity(dir.x * 1.1, 0.55, dir.z * 1.1);
            mob.playSound(SoundEvents.ENTITY_WARDEN_AGITATED, 2.0f, 1.4f);
            pounce = 60;
        }
    }

    @Override
    public boolean canStart() {
        return prey != null && (phase == Phase.WATCH || phase == Phase.SEARCH);
    }

    @Override
    public boolean shouldRunEveryTick() { return true; }

    @Override
    public void tick() {
        if (prey == null) return;
        if (phase == Phase.WATCH) watch();
        else search();
    }

    /** Держится вдалеке и смотрит. Если подойти, пятится. */
    private void watch() {
        double dist = mob.distanceTo(prey);
        mob.getLookControl().lookAt(prey, 30, 30);
        if (dist > 32) {
            mob.getNavigation().startMovingTo(prey, 0.6);
        } else if (dist < 18 && time % 20 == 0) {
            Vec3d away = mob.getPos().subtract(prey.getPos()).normalize().multiply(8).add(mob.getPos());
            mob.getNavigation().startMovingTo(away.x, away.y, away.z, 0.8);
        }
        mob.setState(mob.getNavigation().isIdle() ? StalkerEntity.STARE : StalkerEntity.CALM);
    }

    /** Обходит место, где в последний раз был игрок, открывает двери и слушает. */
    private void search() {
        if (lastKnown == null) lastKnown = prey.getPos();
        openDoors();
        if (listen > 0) {
            listen--;
            mob.getNavigation().stop();
            mob.setState(StalkerEntity.LISTEN);
            return;
        }
        mob.setState(StalkerEntity.CALM);
        if (!mob.getNavigation().isIdle()) return;
        if (walking) {
            // Дошёл: замирает и слушает
            walking = false;
            listen = 40 + mob.getRandom().nextInt(40);
        } else {
            double x = lastKnown.x + mob.getRandom().nextInt(17) - 8;
            double z = lastKnown.z + mob.getRandom().nextInt(17) - 8;
            mob.getNavigation().startMovingTo(x, lastKnown.y, z, 0.65);
            walking = true;
        }
    }

    private void openDoors() {
        if (time % 5 != 0) return;
        for (BlockPos p : BlockPos.iterate(mob.getBlockPos().add(-1, 0, -1), mob.getBlockPos().add(1, 1, 1))) {
            BlockState state = mob.getWorld().getBlockState(p);
            if (state.getBlock() instanceof DoorBlock door && DoorBlock.canOpenByHand(state)
                    && !state.get(DoorBlock.OPEN)) {
                door.setOpen(mob, mob.getWorld(), state, p.toImmutable(), true);
                return;
            }
        }
    }
}
