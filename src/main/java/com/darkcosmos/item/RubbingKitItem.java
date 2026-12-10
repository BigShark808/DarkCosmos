package com.darkcosmos.item;

import com.darkcosmos.block.GlyphStoneBlock;
import com.darkcosmos.registry.ModBlocks;
import com.darkcosmos.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RubbingKitItem extends Item {
    public RubbingKitItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = ctx.getPlayer();
        if (!state.is(ModBlocks.GLYPH_STONE.get()) || player == null) return InteractionResult.PASS;

        if (state.getValue(GlyphStoneBlock.WORN)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.darkcosmos.stone_worn").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(GlyphStoneBlock.WORN, true), 3);
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0f, 0.6f);
            ItemStack rubbing = new ItemStack(ModItems.GLYPH_RUBBING.get());
            if (!player.getInventory().add(rubbing)) player.drop(rubbing, false);
            ctx.getItemInHand().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(ctx.getHand()));
            player.displayClientMessage(Component.translatable("message.darkcosmos.rubbing_taken").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.rubbing_kit.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
