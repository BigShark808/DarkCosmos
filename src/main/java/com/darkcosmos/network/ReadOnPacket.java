package com.darkcosmos.network;

import com.darkcosmos.mind.Awakening;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client to server: the player chose "Read on" on the codex's warning page. */
public record ReadOnPacket() {
    public void encode(FriendlyByteBuf buf) {}

    public static ReadOnPacket decode(FriendlyByteBuf buf) {
        return new ReadOnPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) Awakening.tryAwaken(player);
    }
}
