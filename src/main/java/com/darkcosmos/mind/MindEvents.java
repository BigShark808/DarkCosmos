package com.darkcosmos.mind;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.config.DCConfig;
import com.darkcosmos.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class MindEvents {
    public static final TagKey<Item> CALMING_FOODS = TagKey.create(Registries.ITEM, DarkCosmos.id("calming_foods"));

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        @SubscribeEvent
        public static void registerCaps(RegisterCapabilitiesEvent event) {
            event.register(PlayerMind.class);
        }
    }

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void attach(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                MindCapability.Provider provider = new MindCapability.Provider();
                event.addCapability(MindCapability.KEY, provider);
                event.addListener(provider::invalidate);
            }
        }

        @SubscribeEvent
        public static void clone(PlayerEvent.Clone event) {
            Player original = event.getOriginal();
            original.reviveCaps();
            MindCapability.get(original).ifPresent(old -> MindCapability.get(event.getEntity()).ifPresent(mind -> {
                if (event.isWasDeath()) mind.copyOnDeath(old);
                else mind.copyAll(old);
            }));
            original.invalidateCaps();
        }

        @SubscribeEvent
        public static void login(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) Awakening.sync(sp);
        }

        @SubscribeEvent
        public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) Awakening.sync(sp);
        }

        @SubscribeEvent
        public static void changeDim(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.getEntity() instanceof ServerPlayer sp) Awakening.sync(sp);
        }

        @SubscribeEvent
        public static void tick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
            if (player.tickCount % 20 != 0) return;
            MindCapability.get(player).ifPresent(mind -> {
                if (mind.isAwakened() && !player.isCreative() && !player.isSpectator()) {
                    tickSanity(player, mind);
                }
                if (mind.consumeDirty()) Awakening.sync(player);
            });
        }

        @SubscribeEvent
        public static void wake(PlayerWakeUpEvent event) {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            ServerLevel level = player.serverLevel();
            // Only a full night's sleep counts, and only in a room lit by something other than the sky.
            if (!level.isDay()) return;
            if (level.getBrightness(LightLayer.BLOCK, player.blockPosition()) < 7) return;
            MindCapability.get(player).ifPresent(mind -> mind.addSanity(DCConfig.SERVER.sleepRecovery.get().floatValue()));
        }

        @SubscribeEvent
        public static void eat(LivingEntityUseItemEvent.Finish event) {
            if (event.getEntity() instanceof ServerPlayer player && event.getItem().is(CALMING_FOODS)) {
                MindCapability.get(player).ifPresent(mind -> mind.addSanity(DCConfig.SERVER.calmingFoodRecovery.get().floatValue()));
            }
        }
    }

    private static void tickSanity(ServerPlayer player, PlayerMind mind) {
        DCConfig.Server cfg = DCConfig.SERVER;
        Level level = player.level();
        BlockPos pos = player.blockPosition();

        float drain = 0f;
        if (level.dimension() == Level.OVERWORLD) {
            if (pos.getY() < 0 && level.getMaxLocalRawBrightness(pos) < cfg.darknessLightLevel.get()) {
                drain += cfg.darknessDrain.get().floatValue();
            }
        } else {
            drain += cfg.otherDimensionDrain.get().floatValue();
        }

        if (drain > 0f) {
            ItemStack charm = findWardCharm(player);
            if (!charm.isEmpty()) {
                drain *= (float) (1.0 - cfg.wardCharmReduction.get());
                charm.hurtAndBreak(1, player, p -> {});
            }
        }

        float recovery = 0f;
        if (nearLitCampfire(level, pos)) recovery += cfg.campfireRecovery.get().floatValue();
        if (petNearby(player)) recovery += cfg.petRecovery.get().floatValue();

        float delta = recovery - drain;
        if (delta != 0f) mind.addSanity(delta);
    }

    private static ItemStack findWardCharm(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.WARD_CHARM.get())) return stack;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModItems.WARD_CHARM.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static boolean nearLitCampfire(Level level, BlockPos center) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
            if (CampfireBlock.isLitCampfire(level.getBlockState(p))) return true;
        }
        return false;
    }

    private static boolean petNearby(ServerPlayer player) {
        return !player.level().getEntitiesOfClass(TamableAnimal.class, player.getBoundingBox().inflate(8),
                pet -> pet.isTame() && pet.isOwnedBy(player)).isEmpty();
    }

    private MindEvents() {}
}
