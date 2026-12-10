package com.darkcosmos.pvp;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.entity.DCMonster;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.worldgen.DCStructures;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Keeps every Dark Cosmos threat away from Dormant players, and Drowned Chapel vaults sealed to them. */
@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID)
public final class DormantGuard {

    private static boolean isDormantPlayer(Entity e) {
        return e instanceof Player p && !MindCapability.isAwakened(p);
    }

    private static boolean fromDCMonster(Entity e) {
        for (int i = 0; e != null && i < 4; i++) {
            if (e instanceof DCMonster) return true;
            e = e instanceof Projectile proj ? proj.getOwner() : null;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attack(LivingAttackEvent event) {
        if (isDormantPlayer(event.getEntity())
                && (fromDCMonster(event.getSource().getEntity()) || fromDCMonster(event.getSource().getDirectEntity()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void impact(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && isDormantPlayer(hit.getEntity()) && fromDCMonster(event.getProjectile())) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void target(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof DCMonster && event.getNewTarget() != null && !DCMonster.canHunt(event.getNewTarget())
                && event.getNewTarget() instanceof Player) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void openContainer(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level) || MindCapability.isAwakened(player)) return;
        if (!(level.getBlockEntity(event.getPos()) instanceof BaseContainerBlockEntity)) return;
        if (!DCStructures.inChapel(level, event.getPos())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        player.displayClientMessage(Component.translatable("container.isLocked", Component.translatable("block.minecraft.chest")), true);
        level.playSound(null, event.getPos(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    @SubscribeEvent
    public static void breakContainer(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (!(event.getLevel() instanceof ServerLevel level) || player == null || MindCapability.isAwakened(player)) return;
        if (level.getBlockEntity(event.getPos()) instanceof BaseContainerBlockEntity && DCStructures.inChapel(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    private DormantGuard() {}
}
