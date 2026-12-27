package com.ali.tensuraaliaddon.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * Client-side rendering compatibility helpers for first-person body mods
 * (such as First-Person Model and Real Camera).
 */
public final class ClientRenderCompat {
    private ClientRenderCompat() {
    }

    /**
     * Returns true when rendering the local player's body in live first-person gameplay
     * (i.e. camera is FIRST_PERSON and no GUI/inventory screen is open).
     * Used to hide head/neck/back 3D ornaments so they never clip into the camera while
     * keeping them fully visible in third-person, multiplayer, and inventory paperdolls.
     */
    public static boolean isLocalFirstPersonBodyView(AbstractClientPlayer player) {
        if (player == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return player == mc.player
                && mc.screen == null
                && mc.options.getCameraType().isFirstPerson();
    }
}
