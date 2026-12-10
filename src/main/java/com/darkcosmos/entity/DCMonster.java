package com.darkcosmos.entity;

import com.darkcosmos.mind.MindCapability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Base for every Dark Cosmos creature. Dormant players never see, hear, get targeted by
 * or get hurt by one: the entity is not sent to their client, its sounds only go to
 * Awakened players, and it drops any Dormant target.
 */
public abstract class DCMonster extends Monster {
    protected DCMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** Only Awakened players in Survival or Adventure can be hunted. */
    public static boolean canHunt(LivingEntity entity) {
        return entity instanceof Player p && !p.isCreative() && !p.isSpectator() && MindCapability.isAwakened(p);
    }

    @Override
    public boolean broadcastToPlayer(ServerPlayer player) {
        return MindCapability.isAwakened(player);
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (isSilent() || !(level() instanceof ServerLevel server)) return;
        double range = 16.0 * Math.max(1.0f, volume);
        for (ServerPlayer p : server.players()) {
            if (MindCapability.isAwakened(p) && p.distanceToSqr(this) < range * range) {
                p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound), getSoundSource(),
                        getX(), getY(), getZ(), volume, pitch, random.nextLong()));
            }
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && getTarget() instanceof Player p && !canHunt(p)) {
            setTarget(null);
        }
    }
}
