package com.darkcosmos.item;

import com.darkcosmos.config.DCConfig;
import com.darkcosmos.mind.Awakening;
import com.darkcosmos.mind.MindCapability;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Dormant players can only craft it into a codex. Awakened players can decode it for Insight. */
public class GlyphRubbingItem extends Item {
    public GlyphRubbingItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.success(stack);

        switch (Awakening.tryAdvanceInsight(sp, DCConfig.SERVER.maxInsightFromRubbings.get())) {
            case NOT_AWAKENED -> sp.displayClientMessage(Component.translatable("message.darkcosmos.rubbing_dormant").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
            case CAPPED -> sp.displayClientMessage(Component.translatable("message.darkcosmos.rubbing_capped").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
            case MILESTONE_MISSING -> {
                int next = MindCapability.get(sp).map(m -> m.getInsight() + 1).orElse(1);
                sp.displayClientMessage(Component.translatable("message.darkcosmos.milestone." + next).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
            }
            case GAINED -> {
                MindCapability.get(sp).ifPresent(m -> m.addSanity(-DCConfig.SERVER.decodeCost.get().floatValue()));
                level.playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8f, 0.4f);
                if (!sp.getAbilities().instabuild) stack.shrink(1);
            }
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.glyph_rubbing.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
