package com.darkcosmos.pvp;

import com.darkcosmos.DarkCosmos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Players can never harm each other. Always on, no config.
 * Every route resolves the real owner of the damage (projectile shooter, TNT igniter,
 * pet owner, potion thrower, effect cloud owner) and cancels it when that owner is
 * another player.
 */
@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID)
public final class PvpGuard {

    /** Harmful effects another player just gave a player, removed on that player's next tick. */
    private static final Map<UUID, List<PendingEffect>> PENDING = new ConcurrentHashMap<>();

    private record PendingEffect(MobEffect effect, MobEffectInstance previous) {}

    /** Walks owner links (projectile, TNT, effect cloud, pet...) up to a player, or null. */
    public static Player resolvePlayer(Entity entity) {
        for (int depth = 0; entity != null && depth < 6; depth++) {
            if (entity instanceof Player player) return player;
            if (entity instanceof TraceableEntity traceable) {
                entity = traceable.getOwner();
            } else if (entity instanceof OwnableEntity ownable) {
                entity = ownable.getOwner();
            } else {
                return null;
            }
        }
        return null;
    }

    public static Player resolvePlayer(DamageSource source) {
        Player p = resolvePlayer(source.getEntity());
        return p != null ? p : resolvePlayer(source.getDirectEntity());
    }

    /** True when {@code harmer} resolves to a player other than {@code victim}. */
    public static boolean isOtherPlayer(Entity victim, Entity harmer) {
        if (!(victim instanceof Player)) return false;
        Player owner = resolvePlayer(harmer);
        return owner != null && owner != victim;
    }

    private static boolean blocked(LivingEntity victim, DamageSource source) {
        if (!(victim instanceof Player)) return false;
        Player owner = resolvePlayer(source);
        return owner != null && owner != victim;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        if (blocked(event.getEntity(), event.getSource())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingHurtEvent event) {
        if (blocked(event.getEntity(), event.getSource())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDamage(LivingDamageEvent event) {
        if (blocked(event.getEntity(), event.getSource())) event.setCanceled(true);
    }

    /** Arrows, tridents, fishing hooks and potions from one player pass through other players. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        Projectile projectile = event.getProjectile();
        if (isOtherPlayer(hit.getEntity(), projectile)) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    /** Pets and summons never pick another player as a target. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewTarget();
        if (target instanceof Player && isOtherPlayer(target, event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** Splash and lingering potions, tipped arrows, effect clouds: harmful effects from another player are undone. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof Player victim) || victim.level().isClientSide) return;
        MobEffectInstance added = event.getEffectInstance();
        if (added.getEffect().getCategory() != MobEffectCategory.HARMFUL) return;
        if (!isOtherPlayer(victim, event.getEffectSource())) return;
        MobEffectInstance previous = event.getOldEffectInstance() == null ? null : new MobEffectInstance(event.getOldEffectInstance());
        PENDING.computeIfAbsent(victim.getUUID(), k -> new ArrayList<>()).add(new PendingEffect(added.getEffect(), previous));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || event.player.level().isClientSide) return;
        List<PendingEffect> pending = PENDING.remove(event.player.getUUID());
        if (pending == null) return;
        for (PendingEffect p : pending) {
            event.player.removeEffect(p.effect());
            if (p.previous() != null) event.player.addEffect(p.previous());
        }
    }

    private PvpGuard() {}
}
