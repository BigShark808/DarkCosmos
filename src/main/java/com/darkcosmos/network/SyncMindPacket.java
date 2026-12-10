package com.darkcosmos.network;

import com.darkcosmos.client.ClientMind;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server to client: this player's own Sanity, Insight and Awakened state. Only ever sent to that player. */
public record SyncMindPacket(float sanity, int insight, boolean awakened) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(sanity);
        buf.writeVarInt(insight);
        buf.writeBoolean(awakened);
    }

    public static SyncMindPacket decode(FriendlyByteBuf buf) {
        return new SyncMindPacket(buf.readFloat(), buf.readVarInt(), buf.readBoolean());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientMind.apply(this));
    }
}
