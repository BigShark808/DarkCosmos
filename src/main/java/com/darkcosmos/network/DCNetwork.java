package com.darkcosmos.network;

import com.darkcosmos.DarkCosmos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class DCNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            DarkCosmos.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SyncMindPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncMindPacket::encode)
                .decoder(SyncMindPacket::decode)
                .consumerMainThread(SyncMindPacket::handle)
                .add();
        CHANNEL.messageBuilder(ReadOnPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ReadOnPacket::encode)
                .decoder(ReadOnPacket::decode)
                .consumerMainThread(ReadOnPacket::handle)
                .add();
    }

    public static void sendTo(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    private DCNetwork() {}
}
