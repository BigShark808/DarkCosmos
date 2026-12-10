package com.darkcosmos.worldgen;

import com.darkcosmos.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A lone weathered pillar: a mossy base and one Glyph Stone on top, sometimes leaning stones around it. */
public class GlyphStoneFeature extends Feature<NoneFeatureConfiguration> {
    public GlyphStoneFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos pos = ctx.origin();
        RandomSource random = ctx.random();

        BlockState below = level.getBlockState(pos.below());
        if (!below.isFaceSturdy(level, pos.below(), Direction.UP)) return false;
        if (!level.getFluidState(pos).isEmpty() || !level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) return false;

        BlockState base = random.nextBoolean() ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.COBBLED_DEEPSLATE.defaultBlockState();
        level.setBlock(pos, base, 2);
        level.setBlock(pos.above(), ModBlocks.GLYPH_STONE.get().defaultBlockState(), 2);

        // Scattered fallen stones around the pillar.
        int extras = random.nextInt(3);
        for (int i = 0; i < extras; i++) {
            BlockPos p = pos.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            if (p.equals(pos)) continue;
            BlockPos ground = p;
            for (int dy = 2; dy >= -2; dy--) {
                BlockPos t = p.above(dy);
                if (level.isEmptyBlock(t) && level.getBlockState(t.below()).isFaceSturdy(level, t.below(), Direction.UP)) {
                    ground = t;
                    level.setBlock(ground, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
                    break;
                }
            }
        }
        return true;
    }
}
