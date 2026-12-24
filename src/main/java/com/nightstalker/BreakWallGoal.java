package com.nightstalker;

import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import java.util.EnumSet;

/** Если до игрока не добраться (он заперся в доме), проламывает проход. */
public class BreakWallGoal extends Goal {
    private static final float MAX_HARDNESS = 5.0f; // обсидиан и бедрок не ломает

    private final StalkerEntity mob;
    private BlockPos pos;
    private int progress, needed, stuck;

    public BreakWallGoal(StalkerEntity mob) {
        this.mob = mob;
        setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    @Override
    public boolean canStart() {
        LivingEntity target = mob.getTarget();
        World world = mob.getWorld();
        if (target == null || !world.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) return false;

        Path path = mob.getNavigation().getCurrentPath();
        boolean noWay = path == null || !path.reachesTarget();
        if (!noWay || !(mob.horizontalCollision || mob.getNavigation().isIdle())) {
            stuck = 0;
            return false;
        }
        if (++stuck < 8) return false;
        pos = findObstacle(target);
        return pos != null;
    }

    private BlockPos findObstacle(LivingEntity target) {
        // Игрок прямо снизу или сверху: копает пол или потолок
        double dx = target.getX() - mob.getX();
        double dz = target.getZ() - mob.getZ();
        double dy0 = target.getY() - mob.getY();
        if (dx * dx + dz * dz < 9) {
            BlockPos vertical = dy0 < -2 ? mob.getBlockPos().down()
                    : dy0 > 2 ? BlockPos.ofFloored(mob.getX(), mob.getBoundingBox().maxY + 0.3, mob.getZ())
                    : null;
            if (vertical != null && breakable(vertical)) return vertical;
        }
        // Выше игрока не достать: лучше лезть по стене
        if (dy0 > 1.5) return null;

        Vec3d dir = target.getPos().subtract(mob.getPos()).multiply(1, 0, 1).normalize();
        Box ahead = mob.getBoundingBox().offset(dir.multiply(0.6));
        int feet = net.minecraft.util.math.MathHelper.floor(mob.getY() + 0.5);
        // Сначала уровень головы и груди, потом ноги
        for (int dy : new int[]{1, 2, 0}) {
            if (dy >= mob.getHeight()) continue;
            for (BlockPos p : BlockPos.iterate(
                    BlockPos.ofFloored(ahead.minX, feet + dy, ahead.minZ),
                    BlockPos.ofFloored(ahead.maxX, feet + dy, ahead.maxZ))) {
                if (!breakable(p)) continue;
                // Нижний блок оставляет, только если на него реально можно шагнуть в полный рост
                VoxelShape shape = mob.getWorld().getBlockState(p).getCollisionShape(mob.getWorld(), p);
                if (dy == 0 && shape.getMax(net.minecraft.util.math.Direction.Axis.Y) <= 1.0
                        && mob.getWorld().getBlockState(p.up()).getCollisionShape(mob.getWorld(), p.up()).isEmpty()
                        && mob.getWorld().getBlockState(p.up(2)).getCollisionShape(mob.getWorld(), p.up(2)).isEmpty()
                        && mob.getWorld().getBlockState(p.up(3)).getCollisionShape(mob.getWorld(), p.up(3)).isEmpty()) {
                    continue;
                }
                return p.toImmutable();
            }
        }
        return null;
    }

    private boolean breakable(BlockPos p) {
        World world = mob.getWorld();
        BlockState state = world.getBlockState(p);
        float hardness = state.getHardness(world, p);
        return !state.getCollisionShape(world, p).isEmpty()
                && hardness >= 0 && hardness <= MAX_HARDNESS
                && !state.hasBlockEntity(); // сундуки и печки не трогаем
    }

    @Override
    public boolean shouldContinue() {
        return mob.getTarget() != null && pos != null && progress < needed
                && breakable(pos) && pos.getSquaredDistance(mob.getPos()) < 16;
    }

    @Override
    public void start() {
        progress = 0;
        float hardness = mob.getWorld().getBlockState(pos).getHardness(mob.getWorld(), pos);
        needed = 15 + (int) (hardness * 15);
        if (mob.isPursuing()) needed /= 2;
        mob.getNavigation().stop();
        mob.setState(StalkerEntity.BREAK);
    }

    @Override
    public void tick() {
        World world = mob.getWorld();
        mob.getLookControl().lookAt(Vec3d.ofCenter(pos));
        progress++;
        if (progress % 10 == 1) {
            mob.swingHand(Hand.MAIN_HAND);
            mob.playSound(SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR, 1.2f, 0.6f);
        }
        world.setBlockBreakingInfo(mob.getId(), pos, Math.min(9, progress * 10 / needed));
        if (progress >= needed) {
            world.breakBlock(pos, true, mob);
        }
    }

    @Override
    public void stop() {
        mob.getWorld().setBlockBreakingInfo(mob.getId(), pos, -1);
        mob.setState(mob.getTarget() == null ? StalkerEntity.CALM : StalkerEntity.CHASE);
        pos = null;
        stuck = 0;
    }

    @Override
    public boolean shouldRunEveryTick() { return true; }
}
