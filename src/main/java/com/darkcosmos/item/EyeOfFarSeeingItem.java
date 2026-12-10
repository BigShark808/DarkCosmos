package com.darkcosmos.item;

import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.worldgen.DCStructures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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

/** Points the way to the nearest place the world is thin (for now, Drowned Chapels) within 256 blocks. Costs Sanity. */
public class EyeOfFarSeeingItem extends Item {
    private static final String[] DIRECTIONS = {"south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"};

    public EyeOfFarSeeingItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResultHolder.success(stack);
        if (!MindCapability.isAwakened(player)) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.eye_dormant").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        player.getCooldowns().addCooldown(this, 100);
        BlockPos found = server.findNearestMapStructure(DCStructures.EYE_REVEALS, player.blockPosition(), 16, false);
        MindCapability.get(player).ifPresent(m -> m.addSanity(-5f));
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        server.playSound(null, player.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 0.8f, 0.4f);
        if (found == null) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.eye_nothing").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
        } else {
            double dx = found.getX() - player.getX(), dz = found.getZ() - player.getZ();
            int dist = (int) Math.sqrt(dx * dx + dz * dz);
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            int idx = Math.floorMod((int) Math.round(yaw / 45.0), 8);
            player.displayClientMessage(Component.translatable("message.darkcosmos.eye_found", dist,
                    Component.translatable("direction.darkcosmos." + DIRECTIONS[idx])).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.darkcosmos.eye_of_far_seeing.desc").withStyle(ChatFormatting.DARK_GRAY));
    }
}
