package com.darkcosmos.client;

import net.minecraft.client.Minecraft;

public final class ClientHooks {
    public static void openCodex() {
        Minecraft.getInstance().setScreen(new CodexScreen());
    }

    private ClientHooks() {}
}
