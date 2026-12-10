package com.darkcosmos.registry;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.worldgen.GlyphStoneFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, DarkCosmos.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GLYPH_STONE = FEATURES.register("glyph_stone",
            () -> new GlyphStoneFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}
}
