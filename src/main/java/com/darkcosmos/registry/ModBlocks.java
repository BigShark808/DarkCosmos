package com.darkcosmos.registry;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.block.GlyphStoneBlock;
import com.darkcosmos.block.RitualAltarBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, DarkCosmos.MOD_ID);

    public static final RegistryObject<Block> GLYPH_STONE = BLOCKS.register("glyph_stone",
            () -> new GlyphStoneBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 9.0F)
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistryObject<Block> RITUAL_ALTAR = BLOCKS.register("ritual_altar",
            () -> new RitualAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(3.5F, 9.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)
                    .noOcclusion()));

    /** Palette test blocks (Phase 0): plain building blocks in the Dark Cosmos palette. */
    public static final RegistryObject<Block> DROWNED_BRICKS = BLOCKS.register("drowned_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WARPED_STEM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.DEEPSLATE_BRICKS)));

    public static final RegistryObject<Block> BRUISED_STONE = BLOCKS.register("bruised_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(1.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> BONE_PLASTER = BLOCKS.register("bone_plaster",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.0F, 3.0F)
                    .sound(SoundType.CALCITE)));

    private ModBlocks() {}
}
