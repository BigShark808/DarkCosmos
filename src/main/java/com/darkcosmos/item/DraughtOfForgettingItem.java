package com.darkcosmos.item;

import com.darkcosmos.mind.Awakening;
import com.darkcosmos.mind.MindCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Returns the drinker to Dormant: Insight cleared, items kept. Stand-in for the Ritual of Forgetting. */
public class DraughtOfForgettingItem extends Item {
    public DraughtOfForgettingItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!MindCapability.isAwakened(player)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.darkcosmos.nothing_to_forget").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer sp) Awakening.forget(sp);
        if (entity instanceof Player p && p.getAbilities().instabuild) return stack;
        stack.shrink(1);
        return stack.isEmpty() ? new ItemStack(Items.GLASS_BOTTLE) : stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.draught_of_forgetting.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
