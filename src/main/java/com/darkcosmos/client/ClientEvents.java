package com.darkcosmos.client;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.config.DCConfig;
import com.darkcosmos.mind.SanityStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Deque;

/** Client-side horror: HUD meter and the Uneasy effects. Nothing here reaches the server or other players. */
public final class ClientEvents {

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ClientModBus {
        @SubscribeEvent
        public static void overlays(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "sanity", (gui, g, partialTick, w, h) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.options.hideGui || mc.player == null || mc.player.isCreative() || mc.player.isSpectator()) return;
                if (!ClientMind.awakened() || ClientMind.insight() < 1 || !DCConfig.CLIENT.showHud.get()) return;
                int x = 8, y = h - 12, bw = 60;
                float frac = ClientMind.sanity() / 100f;
                int color = switch (ClientMind.stage()) {
                    case LUCID -> 0xFF5E8C8A;
                    case UNEASY -> 0xFF7A6A8E;
                    case FRAYING -> 0xFF6B3F63;
                    case UNMOORED -> 0xFF4A1C2E;
                };
                g.fill(x - 1, y - 1, x + bw + 1, y + 4, 0xAA0D0B12);
                g.fill(x, y, x + Math.round(bw * frac), y + 3, color);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, value = Dist.CLIENT)
    public static final class ClientForgeBus {
        private static final Deque<long[]> FOOTSTEPS = new ArrayDeque<>();

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientMind.reset();
            FOOTSTEPS.clear();
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            ClientLevel level = mc.level;
            if (player == null || level == null || mc.isPaused()) return;

            playQueuedFootsteps(level, player);

            if (!ClientMind.awakened() || player.isCreative() || player.isSpectator()) return;
            SanityStage stage = ClientMind.stage();
            if (stage == SanityStage.LUCID) return;

            double freq = DCConfig.CLIENT.effectFrequency.get();
            if (freq <= 0) return;
            // Roughly one of each effect every ~2 minutes while Uneasy; deeper stages are busier.
            double perTick = freq / (20.0 * 120.0) * switch (stage) {
                case UNEASY -> 1.0;
                case FRAYING -> 2.0;
                default -> 3.0;
            };
            RandomSource r = level.random;
            if (DCConfig.CLIENT.whispers.get() && r.nextDouble() < perTick) whisper(level, player, r);
            if (DCConfig.CLIENT.falseFootsteps.get() && r.nextDouble() < perTick) queueFootsteps(level, player, r);
            if (DCConfig.CLIENT.torchFlicker.get() && r.nextDouble() < perTick) flickerTorch(level, player, r);
        }

        private static Vec3 behind(LocalPlayer player, RandomSource r, double dist) {
            Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
            double side = (r.nextDouble() - 0.5) * 2.0;
            return player.position().subtract(look.scale(dist)).add(look.z * side, 0, -look.x * side);
        }

        private static void whisper(ClientLevel level, LocalPlayer player, RandomSource r) {
            Vec3 p = behind(player, r, 3 + r.nextDouble() * 3);
            level.playLocalSound(p.x, player.getEyeY(), p.z, SoundEvents.SOUL_ESCAPE, SoundSource.AMBIENT,
                    0.35f + r.nextFloat() * 0.2f, 0.5f + r.nextFloat() * 0.2f, false);
        }

        private static void queueFootsteps(ClientLevel level, LocalPlayer player, RandomSource r) {
            Vec3 p = behind(player, r, 4 + r.nextDouble() * 2);
            long now = level.getGameTime();
            int steps = 2 + r.nextInt(3);
            for (int i = 0; i < steps; i++) {
                FOOTSTEPS.add(new long[]{now + 8L * i, Double.doubleToLongBits(p.x), Double.doubleToLongBits(p.y), Double.doubleToLongBits(p.z)});
            }
        }

        private static void playQueuedFootsteps(ClientLevel level, LocalPlayer player) {
            long now = level.getGameTime();
            while (!FOOTSTEPS.isEmpty() && FOOTSTEPS.peek()[0] <= now) {
                long[] s = FOOTSTEPS.poll();
                double x = Double.longBitsToDouble(s[1]), y = Double.longBitsToDouble(s[2]), z = Double.longBitsToDouble(s[3]);
                BlockState ground = level.getBlockState(BlockPos.containing(x, y - 0.5, z));
                if (ground.isAir()) ground = Blocks.STONE.defaultBlockState();
                level.playLocalSound(x, y, z, ground.getSoundType().getStepSound(), SoundSource.HOSTILE, 0.3f, 0.85f, false);
            }
        }

        private static void flickerTorch(ClientLevel level, LocalPlayer player, RandomSource r) {
            BlockPos center = player.blockPosition();
            for (int i = 0; i < 400; i++) {
                BlockPos p = center.offset(r.nextInt(17) - 8, r.nextInt(9) - 4, r.nextInt(17) - 8);
                BlockState s = level.getBlockState(p);
                if (s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH)
                        || s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN) || s.is(BlockTags.CANDLES)) {
                    for (int k = 0; k < 6; k++) {
                        level.addParticle(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5,
                                (r.nextDouble() - 0.5) * 0.02, 0.03, (r.nextDouble() - 0.5) * 0.02);
                    }
                    level.playLocalSound(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, SoundEvents.CANDLE_EXTINGUISH,
                            SoundSource.BLOCKS, 0.6f, 0.7f, false);
                    return;
                }
            }
        }
    }

    private ClientEvents() {}
}
