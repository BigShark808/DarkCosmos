package com.darkcosmos.block;

import com.darkcosmos.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

/** The rites an altar knows. Offerings must be placed in exactly this order. */
public final class Rites {
    public record Rite(String id, List<Supplier<Item>> offerings, boolean fullMoon, Supplier<ItemStack> result) {
        public boolean matches(List<Item> placed) {
            if (placed.size() != offerings.size()) return false;
            for (int i = 0; i < placed.size(); i++) {
                if (placed.get(i) != offerings.get(i).get()) return false;
            }
            return true;
        }
    }

    public static final List<Rite> ALL = List.of(
            new Rite("forgetting",
                    List.of(() -> Items.HONEY_BOTTLE, () -> Items.LILY_OF_THE_VALLEY, ModItems.GLYPH_RUBBING::get),
                    false, () -> new ItemStack(ModItems.DRAUGHT_OF_FORGETTING.get())),
            new Rite("drowned_eye",
                    List.of(ModItems.FORBIDDEN_PAGE::get, () -> Items.PRISMARINE_SHARD, () -> Items.SPIDER_EYE),
                    true, () -> new ItemStack(ModItems.EYE_OF_FAR_SEEING.get())));

    private Rites() {}
}
