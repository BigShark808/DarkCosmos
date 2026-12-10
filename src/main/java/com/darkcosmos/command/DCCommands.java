package com.darkcosmos.command;

import com.darkcosmos.DarkCosmos;
import com.darkcosmos.mind.Awakening;
import com.darkcosmos.mind.MindCapability;
import com.darkcosmos.mind.PlayerMind;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** /darkcosmos debug command: get and set Sanity, Insight and the Awakened state of one player. */
@Mod.EventBusSubscriber(modid = DarkCosmos.MOD_ID)
public final class DCCommands {
    private static final SimpleCommandExceptionType NO_MIND = new SimpleCommandExceptionType(Component.literal("That player has no Dark Cosmos data"));

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("darkcosmos").requires(s -> s.hasPermission(2))
                .then(Commands.literal("get")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> get(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("sanity")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", FloatArgumentType.floatArg(0, PlayerMind.MAX_SANITY))
                                        .executes(c -> setSanity(c.getSource(), EntityArgument.getPlayer(c, "player"), FloatArgumentType.getFloat(c, "value"))))))
                .then(Commands.literal("insight")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", IntegerArgumentType.integer(0, PlayerMind.MAX_INSIGHT))
                                        .executes(c -> setInsight(c.getSource(), EntityArgument.getPlayer(c, "player"), IntegerArgumentType.getInteger(c, "value"))))))
                .then(Commands.literal("awaken")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> awaken(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("forget")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> forget(c.getSource(), EntityArgument.getPlayer(c, "player"))))));
    }

    private static PlayerMind mind(ServerPlayer p) throws CommandSyntaxException {
        return MindCapability.get(p).orElseThrow(NO_MIND::create);
    }

    private static int get(CommandSourceStack src, ServerPlayer p) throws CommandSyntaxException {
        PlayerMind m = mind(p);
        src.sendSuccess(() -> Component.literal(String.format("%s: %s, Sanity %.1f (%s), Insight %d",
                p.getGameProfile().getName(), m.isAwakened() ? "Awakened" : "Dormant", m.getSanity(), m.getStage(), m.getInsight())), false);
        return 1;
    }

    private static int setSanity(CommandSourceStack src, ServerPlayer p, float value) throws CommandSyntaxException {
        mind(p).setSanity(value);
        Awakening.sync(p);
        return get(src, p);
    }

    private static int setInsight(CommandSourceStack src, ServerPlayer p, int value) throws CommandSyntaxException {
        PlayerMind m = mind(p);
        if (!m.isAwakened() && value > 0) Awakening.awaken(p, m);
        Awakening.setInsight(p, m, value);
        return get(src, p);
    }

    private static int awaken(CommandSourceStack src, ServerPlayer p) throws CommandSyntaxException {
        PlayerMind m = mind(p);
        if (!m.isAwakened()) Awakening.awaken(p, m);
        return get(src, p);
    }

    private static int forget(CommandSourceStack src, ServerPlayer p) throws CommandSyntaxException {
        Awakening.forget(p);
        return get(src, p);
    }

    private DCCommands() {}
}
