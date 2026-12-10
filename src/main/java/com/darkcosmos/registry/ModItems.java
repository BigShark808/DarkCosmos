package com.darkcosmos.registry;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, DarkCosmos.MOD_ID);

    public static final RegistryObject<Item> RUBBING_KIT = ITEMS.register("rubbing_kit",
            () -> new RubbingKitItem(new Item.Properties().durability(8)));

    public static final RegistryObject<Item> GLYPH_RUBBING = ITEMS.register("glyph_rubbing",
            () -> new GlyphRubbingItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> TOME = ITEMS.register("weathered_codex",
            () -> new TomeItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> WARD_CHARM = ITEMS.register("ward_charm",
            () -> new WardCharmItem(new Item.Properties().durability(240)));

    public static final RegistryObject<Item> DRAUGHT_OF_FORGETTING = ITEMS.register("draught_of_forgetting",
            () -> new DraughtOfForgettingItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> GLYPH_STONE = block(ModBlocks.GLYPH_STONE);
    public static final RegistryObject<Item> DROWNED_BRICKS = block(ModBlocks.DROWNED_BRICKS);
    public static final RegistryObject<Item> BRUISED_STONE = block(ModBlocks.BRUISED_STONE);
    public static final RegistryObject<Item> BONE_PLASTER = block(ModBlocks.BONE_PLASTER);

    private static RegistryObject<Item> block(RegistryObject<Block> block) {
        return ITEMS.register(block.getId().getPath(), () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private ModItems() {}
}
