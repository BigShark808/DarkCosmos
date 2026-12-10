package com.darkcosmos.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Carried anywhere in the inventory, it absorbs part of each Sanity drain and wears out. Curios slot comes later. */
public class WardCharmItem extends Item {
    public WardCharmItem(Properties props) {
        super(props);
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.ward_charm.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
