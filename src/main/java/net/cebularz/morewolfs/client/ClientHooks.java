package net.cebularz.morewolfs.client;

import net.cebularz.morewolfs.client.tome.WolfTomeScreen;
import net.minecraft.client.Minecraft;

/** Client-only entry points called from common code behind an isClientSide check. */
public final class ClientHooks {
    private ClientHooks() {
    }

    public static void openWolfTome() {
        Minecraft.getInstance().setScreen(new WolfTomeScreen());
    }
}
