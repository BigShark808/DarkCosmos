package com.darkcosmos.spawn;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.config.DCConfig;
import com.darkcosmos.entity.DCMonster;
import com.darkcosmos.entity.Glyphmite;
import com.darkcosmos.entity.HollowWatcher;
import com.darkcosmos.entity.Tidebound;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.mind.PlayerMind;
import com.darkcosmos.mind.SanityStage;
import com.darkcosmos.registry.ModEntities;
import com.darkcosmos.worldgen.DCStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Predicate;

/**
 * All Dark Cosmos creatures come from here, never from biome spawn lists, so they only
 * ever appear around Awakened players and only when that player's state calls for them.
 */
@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID)
public final class DCSpawner {
    private static final int INTERVAL = 200; // one roll every 10 seconds per player

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if ((player.tickCount + player.getId()) % INTERVAL != 0) return;
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) return;
        double mult = DCConfig.SERVER.spawnRateMultiplier.get();
        if (mult <= 0) return;
        PlayerMind mind = MindCapability.get(player).orElse(null);
        if (mind == null || !mind.isAwakened()) return;

        ServerLevel level = player.serverLevel();
        RandomSource r = player.getRandom();
        SanityStage stage = mind.getStage();
        double stageMult = switch (stage) {
            case LUCID -> 0.0;
            case UNEASY -> 1.0;
            case FRAYING -> 2.0;
            case UNMOORED -> 4.0;
        };

        if (DCConfig.SERVER.spawnWatchers.get()) tryWatcher(level, player, r, 0.03 * stageMult * mult);
        if (DCConfig.SERVER.spawnTidebound.get()) tryTidebound(level, player, mind, r, mult);
        if (DCConfig.SERVER.spawnGlyphmites.get() && stage.ordinal() >= SanityStage.FRAYING.ordinal()) {
            tryGlyphmites(level, player, r, 0.04 * stageMult * mult);
        }
    }

    private static void tryWatcher(ServerLevel level, ServerPlayer player, RandomSource r, double chance) {
        if (chance <= 0 || r.nextDouble() >= chance) return;
        if (level.dimension() != Level.OVERWORLD || player.getY() >= 0) return;
        if (level.getMaxLocalRawBrightness(player.blockPosition()) >= 8) return;
        if (!level.getEntitiesOfClass(HollowWatcher.class, player.getBoundingBox().inflate(96)).isEmpty()) return;
        BlockPos pos = findSpot(level, player, r, 18, 30, true, 3,
                p -> level.getMaxLocalRawBrightness(p) < 5 && level.getFluidState(p).isEmpty());
        if (pos != null) spawn(level, ModEntities.HOLLOW_WATCHER.get(), pos, r);
    }

    private static void tryTidebound(ServerLevel level, ServerPlayer player, PlayerMind mind, RandomSource r, double mult) {
        boolean inChapel = DCStructures.inChapel(level, player.blockPosition());
        int nearby = level.getEntitiesOfClass(Tidebound.class, player.getBoundingBox().inflate(48)).size();
        if (inChapel) {
            if (nearby >= 5 || r.nextDouble() >= 0.25 * mult) return;
            BlockPos pos = findSpot(level, player, r, 6, 14, false, 2, p -> true);
            if (pos != null) spawnTidebound(level, pos, r);
            return;
        }
        if (mind.getInsight() < 1 && mind.getStage() == SanityStage.LUCID) return;
        if (level.isDay() || nearby >= 4) return;
        Holder<Biome> biome = level.getBiome(player.blockPosition());
        if (!(biome.is(BiomeTags.IS_BEACH) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_RIVER))) return;
        if (r.nextDouble() >= 0.05 * mult) return;
        BlockPos pos = findSpot(level, player, r, 16, 28, false, 2, p -> nearWater(level, p));
        if (pos == null) return;
        int group = 1 + r.nextInt(2);
        for (int i = 0; i < group; i++) spawnTidebound(level, pos, r);
    }

    private static void tryGlyphmites(ServerLevel level, ServerPlayer player, RandomSource r, double chance) {
        if (chance <= 0 || r.nextDouble() >= chance) return;
        if (level.getEntitiesOfClass(Glyphmite.class, player.getBoundingBox().inflate(32)).size() >= 6) return;
        BlockPos pos = findSpot(level, player, r, 6, 14, false, 1, p -> level.getFluidState(p).isEmpty());
        if (pos == null) return;
        int group = 2 + r.nextInt(3);
        for (int i = 0; i < group; i++) spawn(level, ModEntities.GLYPHMITE.get(), pos, r);
    }

    private static void spawnTidebound(ServerLevel level, BlockPos pos, RandomSource r) {
        EntityType<? extends DCMonster> type = r.nextFloat() < 0.3f ? ModEntities.TIDEBOUND_CALLER.get() : ModEntities.TIDEBOUND.get();
        spawn(level, type, pos, r);
    }

    private static boolean nearWater(ServerLevel level, BlockPos pos) {
        for (Direction d : Direction.values()) {
            if (level.getFluidState(pos.relative(d)).is(FluidTags.WATER)) return true;
        }
        return level.getFluidState(pos).is(FluidTags.WATER);
    }

    /** A random standable spot at the given distance; {@code behind} keeps it out of the player's view. */
    private static BlockPos findSpot(ServerLevel level, ServerPlayer player, RandomSource r, int min, int max,
                                     boolean behind, int height, Predicate<BlockPos> extra) {
        Vec3 look = player.getLookAngle();
        double baseAngle = Math.atan2(-look.x, look.z);
        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = behind ? baseAngle + Math.PI + (r.nextDouble() - 0.5) * (Math.PI * 2 / 3) : r.nextDouble() * Math.PI * 2;
            double dist = Mth.nextDouble(r, min, max);
            int x = Mth.floor(player.getX() - Math.sin(angle) * dist);
            int z = Mth.floor(player.getZ() + Math.cos(angle) * dist);
            int py = player.getBlockY();
            for (int dy = 6; dy >= -6; dy--) {
                BlockPos p = new BlockPos(x, py + dy, z);
                if (!level.isLoaded(p)) break;
                if (isClear(level, p, height) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP) && extra.test(p)) {
                    return p;
                }
            }
        }
        return null;
    }

    private static boolean isClear(ServerLevel level, BlockPos pos, int height) {
        for (int i = 0; i < height; i++) {
            BlockPos p = pos.above(i);
            if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) return false;
        }
        return true;
    }

    public static void spawn(ServerLevel level, EntityType<? extends Mob> type, BlockPos pos, RandomSource r) {
        Mob mob = type.create(level);
        if (mob == null) return;
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, r.nextFloat() * 360f, 0f);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
        level.addFreshEntity(mob);
    }

    private DCSpawner() {}
}
