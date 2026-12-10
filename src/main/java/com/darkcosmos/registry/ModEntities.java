package com.darkcosmos.registry;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.entity.Glyphmite;
import com.darkcosmos.entity.HollowWatcher;
import com.darkcosmos.entity.Tidebound;
import com.darkcosmos.entity.TideboundCaller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DarkCosmos.MOD_ID);

    public static final RegistryObject<EntityType<HollowWatcher>> HOLLOW_WATCHER = ENTITIES.register("hollow_watcher",
            () -> EntityType.Builder.<HollowWatcher>of(HollowWatcher::new, MobCategory.MONSTER).sized(0.6F, 2.6F).clientTrackingRange(10)
                    .build("hollow_watcher"));

    public static final RegistryObject<EntityType<Tidebound>> TIDEBOUND = ENTITIES.register("tidebound",
            () -> EntityType.Builder.<Tidebound>of(Tidebound::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8)
                    .build("tidebound"));

    public static final RegistryObject<EntityType<TideboundCaller>> TIDEBOUND_CALLER = ENTITIES.register("tidebound_caller",
            () -> EntityType.Builder.<TideboundCaller>of(TideboundCaller::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8)
                    .build("tidebound_caller"));

    public static final RegistryObject<EntityType<Glyphmite>> GLYPHMITE = ENTITIES.register("glyphmite",
            () -> EntityType.Builder.<Glyphmite>of(Glyphmite::new, MobCategory.MONSTER).sized(0.4F, 0.3F).clientTrackingRange(6)
                    .build("glyphmite"));

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(HOLLOW_WATCHER.get(), HollowWatcher.createAttributes().build());
        event.put(TIDEBOUND.get(), Tidebound.createAttributes().build());
        event.put(TIDEBOUND_CALLER.get(), Tidebound.createAttributes().build());
        event.put(GLYPHMITE.get(), Glyphmite.createAttributes().build());
    }

    private ModEntities() {}
}
