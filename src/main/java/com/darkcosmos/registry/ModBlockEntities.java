package com.darkcosmos.registry;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.block.RitualAltarBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DarkCosmos.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<RitualAltarBlockEntity>> RITUAL_ALTAR = BLOCK_ENTITIES.register("ritual_altar",
            () -> BlockEntityType.Builder.of(RitualAltarBlockEntity::new, ModBlocks.RITUAL_ALTAR.get()).build(null));

    private ModBlockEntities() {}
}
