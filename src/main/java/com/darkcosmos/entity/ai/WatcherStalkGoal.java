package com.darkcosmos.entity.ai;

import com.darkcosmos.entity.HollowWatcher;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class WatcherStalkGoal extends Goal {
    private final HollowWatcher watcher;
    private int repath;

    public WatcherStalkGoal(HollowWatcher watcher) {
        this.watcher = watcher;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = watcher.getTarget();
        return t != null && t.isAlive();
    }

    @Override
    public void stop() {
        watcher.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = watcher.getTarget();
        if (target == null) return;
        if (watcher.isObserved()) {
            watcher.getNavigation().stop();
            return;
        }
        watcher.getLookControl().setLookAt(target, 30f, 30f);
        if (--repath <= 0) {
            repath = 8;
            watcher.getNavigation().moveTo(target, 1.0);
        }
        if (target instanceof Player p && watcher.distanceToSqr(target) < 2.25) {
            watcher.touch(p);
        }
    }
}
