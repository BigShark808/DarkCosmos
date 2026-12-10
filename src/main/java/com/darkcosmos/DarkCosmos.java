package com.darkcosmos;

import com.darkcosmos.config.DCConfig;
import com.darkcosmos.network.DCNetwork;
import com.darkcosmos.registry.ModBlockEntities;
import com.darkcosmos.registry.ModBlocks;
import com.darkcosmos.registry.ModEntities;
import com.darkcosmos.registry.ModCreativeTab;
import com.darkcosmos.registry.ModFeatures;
import com.darkcosmos.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(DarkCosmos.MOD_ID)
public class DarkCosmos {
    public static final String MOD_ID = "darkcosmos";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DarkCosmos() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModCreativeTab.TABS.register(modBus);
        ModFeatures.FEATURES.register(modBus);

        modBus.addListener(this::commonSetup);

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, DCConfig.SERVER_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, DCConfig.CLIENT_SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(DCNetwork::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
