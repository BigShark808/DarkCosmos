package com.darkcosmos.client;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.config.DCConfig;
import com.darkcosmos.entity.HollowWatcher;
import com.darkcosmos.mind.SanityStage;
import com.darkcosmos.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fraying and Unmoored effects that live only on this client: phantoms, wrong item names, creeping screen edges. */
public final class FrayingEffects {

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class FrayingModBus {
        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("edge_distortion", (gui, g, partialTick, w, h) -> drawEdges(g, w, h));
        }
    }

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, value = Dist.CLIENT)
    public static final class FrayingForgeBus {
        private static int nextPhantomId = -7_000_000;
        private static Entity phantom;
        private static int phantomAge;

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            phantom = null;
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            ClientLevel level = mc.level;
            if (player == null || level == null || mc.isPaused()) return;

            if (phantom != null) tickPhantom(level, player);

            SanityStage stage = ClientMind.stage();
            if (stage.ordinal() < SanityStage.FRAYING.ordinal() || player.isCreative() || player.isSpectator()) return;
            double freq = DCConfig.CLIENT.effectFrequency.get();
            if (phantom == null && DCConfig.CLIENT.phantoms.get() && freq > 0) {
                double perTick = freq / (20.0 * (stage == SanityStage.UNMOORED ? 60.0 : 150.0));
                if (level.random.nextDouble() < perTick) spawnPhantom(level, player, level.random);
            }
        }

        private static void spawnPhantom(ClientLevel level, LocalPlayer player, RandomSource r) {
            Vec3 look = player.getLookAngle();
            double base = Math.atan2(-look.x, look.z);
            for (int attempt = 0; attempt < 10; attempt++) {
                // At the edge of vision: 35 to 60 degrees off centre, 10 to 20 blocks away.
                double off = Math.toRadians(35 + r.nextDouble() * 25) * (r.nextBoolean() ? 1 : -1);
                double dist = 10 + r.nextDouble() * 10;
                double x = player.getX() - Math.sin(base + off) * dist;
                double z = player.getZ() + Math.cos(base + off) * dist;
                for (int dy = 4; dy >= -4; dy--) {
                    BlockPos p = BlockPos.containing(x, player.getY() + dy, z);
                    if (level.isEmptyBlock(p) && level.isEmptyBlock(p.above()) && level.isEmptyBlock(p.above(2))
                            && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP)) {
                        HollowWatcher ghost = ModEntities.HOLLOW_WATCHER.get().create(level);
                        if (ghost == null) return;
                        float yaw = (float) Math.toDegrees(Math.atan2(player.getX() - x, -(player.getZ() - z))) ;
                        ghost.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0);
                        ghost.setYHeadRot(yaw);
                        ghost.yBodyRot = yaw;
                        ghost.setNoAi(true);
                        ghost.setSilent(true);
                        ghost.setId(nextPhantomId--);
                        level.putNonPlayerEntity(ghost.getId(), ghost);
                        phantom = ghost;
                        phantomAge = 0;
                        return;
                    }
                }
            }
        }

        private static void tickPhantom(ClientLevel level, LocalPlayer player) {
            phantomAge++;
            Vec3 view = player.getViewVector(1.0f).normalize();
            Vec3 to = phantom.position().add(0, 1.5, 0).subtract(player.getEyePosition()).normalize();
            boolean lookedAt = view.dot(to) > 0.93;
            // It is gone the moment you look straight at it, or after a while anyway.
            if ((lookedAt && phantomAge > 5) || phantomAge > 200 || phantom.distanceToSqr(player) < 16) {
                level.removeEntity(phantom.getId(), Entity.RemovalReason.DISCARDED);
                phantom = null;
            }
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent event) {
            if (event.getEntity() == null || event.getToolTip().isEmpty()) return;
            if (ClientMind.stage().ordinal() < SanityStage.FRAYING.ordinal() || !DCConfig.CLIENT.mislabelledItems.get()) return;
            Item item = event.getItemStack().getItem();
            long slot = event.getEntity().level().getGameTime() / 60;
            int itemHash = BuiltInRegistries.ITEM.getId(item);
            int rate = ClientMind.stage() == SanityStage.UNMOORED ? 4 : 9;
            if (Math.floorMod(itemHash * 31L + slot, rate) != 0) return;
            int size = BuiltInRegistries.ITEM.size();
            Item wrong = BuiltInRegistries.ITEM.byId(Math.floorMod(itemHash * 7919 + (int) slot * 104729, size));
            event.getToolTip().set(0, Component.translatable(wrong.getDescriptionId()).withStyle(event.getToolTip().get(0).getStyle()));
        }
    }

    private static void drawEdges(GuiGraphics g, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !DCConfig.CLIENT.edgeDistortion.get()) return;
        SanityStage stage = ClientMind.stage();
        if (stage.ordinal() < SanityStage.FRAYING.ordinal()) return;
        float base = stage == SanityStage.UNMOORED ? 0.6f : 0.35f;
        float t = (mc.player.tickCount + mc.getFrameTime()) / 20f;
        float intensity = base * (0.75f + 0.25f * Mth.sin(t * 1.3f) * Mth.sin(t * 0.37f));
        int bands = 24;
        int ew = (int) (w * 0.18f), eh = (int) (h * 0.18f);
        for (int k = 0; k < bands; k++) {
            float f = 1f - (float) k / bands;
            int alpha = (int) (intensity * f * f * 255);
            int color = (alpha << 24) | 0x24182E;
            int x0 = k * ew / bands, x1 = (k + 1) * ew / bands;
            int y0 = k * eh / bands, y1 = (k + 1) * eh / bands;
            g.fill(x0, 0, x1, h, color);
            g.fill(w - x1, 0, w - x0, h, color);
            g.fill(ew, y0, w - ew, y1, color);
            g.fill(ew, h - y1, w - ew, h - y0, color);
        }
    }

    private FrayingEffects() {}
}
