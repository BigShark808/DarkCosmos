package com.darkcosmos.item;

import com.darkcosmos.mind.MindCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Torn from a drowned book. Reading it costs Sanity; it is also a rite component. */
public class ForbiddenPageItem extends Item {
    private static final int LINES = 5;

    public ForbiddenPageItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            if (!MindCapability.isAwakened(player)) {
                player.displayClientMessage(Component.translatable("message.darkcosmos.page_dormant").withStyle(ChatFormatting.GRAY), true);
            } else {
                int line = level.random.nextInt(LINES);
                player.displayClientMessage(Component.translatable("message.darkcosmos.page." + line).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), false);
                MindCapability.get(player).ifPresent(m -> m.addSanity(-6f));
                player.getCooldowns().addCooldown(this, 100);
            }
        }
        player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 0.5f);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.forbidden_page.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
