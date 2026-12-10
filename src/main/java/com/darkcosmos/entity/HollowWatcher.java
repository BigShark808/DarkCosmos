package com.darkcosmos.entity;

import com.darkcosmos.config.DCConfig;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.mind.SanityStage;
import com.darkcosmos.entity.ai.WatcherStalkGoal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A tall thin shape in deep caves. It only moves while no Awakened player is looking at it.
 * Being looked at drains the looker's Sanity. If it reaches you it takes a large piece of
 * your mind and vanishes; only an Unmoored player takes real damage.
 */
public class HollowWatcher extends DCMonster {
    private boolean observed;

    public HollowWatcher(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new WatcherStalkGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 10, false, false, DCMonster::canHunt));
    }

    public boolean isObserved() {
        return observed;
    }

    @Override
    public void tick() {
        float yaw = getYRot(), head = yHeadRot, body = yBodyRot, pitch = getXRot();
        super.tick();
        if (!level().isClientSide && observed) {
            setYRot(yaw);
            yHeadRot = head;
            yBodyRot = body;
            setXRot(pitch);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level() instanceof ServerLevel server && tickCount % 2 == 0) {
            observed = false;
            float drain = DCConfig.SERVER.watcherSightDrain.get().floatValue() / 10f;
            for (ServerPlayer p : server.players()) {
                if (p.distanceToSqr(this) < 64 * 64 && canHunt(p) && isLookedAtBy(p)) {
                    observed = true;
                    MindCapability.get(p).ifPresent(m -> m.addSanity(-drain));
                }
            }
            if (observed) {
                getNavigation().stop();
                setDeltaMovement(0, getDeltaMovement().y, 0);
            }
        }
    }

    private boolean isLookedAtBy(Player p) {
        Vec3 view = p.getViewVector(1.0F).normalize();
        Vec3 to = new Vec3(getX() - p.getX(), getEyeY() - p.getEyeY(), getZ() - p.getZ()).normalize();
        return view.dot(to) > 0.5 && p.hasLineOfSight(this);
    }

    /** Called by the stalk goal when it reaches its target unseen. */
    public void touch(Player target) {
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false));
        MindCapability.get(target).ifPresent(m -> {
            if (m.getStage() == SanityStage.UNMOORED) {
                target.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
            }
            m.addSanity(-DCConfig.SERVER.watcherTouchCost.get().floatValue());
        });
        playSound(SoundEvents.SCULK_CLICKING_STOP, 1.0f, 0.4f);
        discard();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.DEEPSLATE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SCULK_SHRIEKER_BREAK;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }
}
