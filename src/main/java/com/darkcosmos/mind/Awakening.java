package com.darkcosmos.mind;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.config.DCConfig;
import com.darkcosmos.network.DCNetwork;
import com.darkcosmos.network.SyncMindPacket;
import com.darkcosmos.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;

/** Dormant / Awakened transitions and Insight steps. Everything here acts on one player only. */
public final class Awakening {
    public static final ResourceLocation AWAKENED_ADV = DarkCosmos.id("awakened");

    /** The player pressed "Read on" in the codex. They must be Dormant and holding the codex. */
    public static void tryAwaken(ServerPlayer player) {
        MindCapability.get(player).ifPresent(mind -> {
            if (mind.isAwakened()) return;
            boolean holdsCodex = player.getMainHandItem().is(ModItems.TOME.get()) || player.getOffhandItem().is(ModItems.TOME.get());
            if (!holdsCodex) return;
            awaken(player, mind);
        });
    }

    public static void awaken(ServerPlayer player, PlayerMind mind) {
        mind.setAwakened(true);
        mind.setSanity(PlayerMind.MAX_SANITY);
        award(player, AWAKENED_ADV);
        player.awardRecipesByKey(new ResourceLocation[]{DarkCosmos.id("ward_charm"), DarkCosmos.id("draught_of_forgetting")});
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.PLAYERS, 0.6f, 0.5f);
        player.displayClientMessage(Component.translatable("message.darkcosmos.awakened").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), false);
        sync(player);
    }

    /** Ritual of Forgetting (for now, the Draught of Forgetting): back to Dormant, Insight cleared. */
    public static void forget(ServerPlayer player) {
        MindCapability.get(player).ifPresent(mind -> {
            mind.setAwakened(false);
            mind.setInsight(0);
            mind.setSanity(PlayerMind.MAX_SANITY);
            revoke(player, AWAKENED_ADV);
            for (int i = 1; i <= PlayerMind.MAX_INSIGHT; i++) revoke(player, insightAdvancement(i));
            player.displayClientMessage(Component.translatable("message.darkcosmos.forgotten").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), false);
            sync(player);
        });
    }

    public enum StepResult { GAINED, NOT_AWAKENED, MILESTONE_MISSING, CAPPED }

    /** Try to move the player one Insight step up, respecting milestone gates and the given cap. */
    public static StepResult tryAdvanceInsight(ServerPlayer player, int cap) {
        PlayerMind mind = MindCapability.get(player).orElse(null);
        if (mind == null || !mind.isAwakened()) return StepResult.NOT_AWAKENED;
        int next = mind.getInsight() + 1;
        if (next > Math.min(cap, PlayerMind.MAX_INSIGHT)) return StepResult.CAPPED;
        if (!milestoneMet(player, next)) return StepResult.MILESTONE_MISSING;
        setInsight(player, mind, next);
        return StepResult.GAINED;
    }

    public static void setInsight(ServerPlayer player, PlayerMind mind, int value) {
        int old = mind.getInsight();
        mind.setInsight(value);
        for (int i = 1; i <= PlayerMind.MAX_INSIGHT; i++) {
            if (i <= value) award(player, insightAdvancement(i));
            else revoke(player, insightAdvancement(i));
        }
        if (value > old) {
            player.displayClientMessage(Component.translatable("message.darkcosmos.insight." + value).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), false);
        }
        sync(player);
    }

    public static boolean milestoneMet(ServerPlayer player, int step) {
        if (!DCConfig.SERVER.milestoneGates.get()) return true;
        List<? extends String> list = DCConfig.SERVER.milestoneAdvancements.get();
        if (step < 1 || step > list.size()) return true;
        ResourceLocation id = ResourceLocation.tryParse(list.get(step - 1));
        if (id == null) return true;
        Advancement adv = player.server.getAdvancements().getAdvancement(id);
        if (adv == null) return true;
        return player.getAdvancements().getOrStartProgress(adv).isDone();
    }

    public static ResourceLocation insightAdvancement(int step) {
        return DarkCosmos.id("insight_" + step);
    }

    private static void award(ServerPlayer player, ResourceLocation id) {
        Advancement adv = player.server.getAdvancements().getAdvancement(id);
        if (adv == null) return;
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
        for (String criterion : progress.getRemainingCriteria()) {
            player.getAdvancements().award(adv, criterion);
        }
    }

    private static void revoke(ServerPlayer player, ResourceLocation id) {
        Advancement adv = player.server.getAdvancements().getAdvancement(id);
        if (adv == null) return;
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
        for (String criterion : progress.getCompletedCriteria()) {
            player.getAdvancements().revoke(adv, criterion);
        }
    }

    public static void sync(ServerPlayer player) {
        MindCapability.get(player).ifPresent(mind -> {
            mind.consumeDirty();
            DCNetwork.sendTo(player, new SyncMindPacket(mind.getSanity(), mind.getInsight(), mind.isAwakened()));
        });
    }

    private Awakening() {}
}
