package com.darkcosmos.entity.ai;

import com.darkcosmos.DarkCosmos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.EnumSet;

public class SnuffLightGoal extends Goal {
    public static final TagKey<Block> SNUFFABLE = TagKey.create(Registries.BLOCK, DarkCosmos.id("snuffable"));

    private final PathfinderMob mob;
    private BlockPos target;
    private int cooldown;
    private int ticks;

    public SnuffLightGoal(PathfinderMob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    public static boolean isSnuffable(BlockState state) {
        if (!state.is(SNUFFABLE)) return false;
        return !state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT);
    }

    @Override
    public boolean canUse() {
        if (mob.getTarget() != null || --cooldown > 0) return false;
        cooldown = 40;
        if (!ForgeEventFactory.getMobGriefingEvent(mob.level(), mob)) return false;
        BlockPos c = mob.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-8, -3, -8), c.offset(8, 3, 8))) {
            if (isSnuffable(mob.level().getBlockState(p))) {
                target = p.immutable();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return target != null && ticks < 200 && mob.getTarget() == null && isSnuffable(mob.level().getBlockState(target));
    }

    @Override
    public void start() {
        ticks = 0;
        mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
    }

    @Override
    public void stop() {
        target = null;
    }

    @Override
    public void tick() {
        ticks++;
        if (target == null) return;
        if (mob.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) <= 3.0) {
            snuff(mob.level(), target);
            target = null;
        } else if (ticks % 20 == 0) {
            mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
        }
    }

    private void snuff(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!isSnuffable(state) || !ForgeEventFactory.getMobGriefingEvent(level, mob)) return;
        if (state.hasProperty(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), 3);
        } else {
            level.destroyBlock(pos, true, mob);
        }
        level.playSound(null, pos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.0f, 0.6f);
    }
}
