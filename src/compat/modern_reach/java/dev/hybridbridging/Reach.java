package dev.hybridbridging;

import net.minecraft.client.Minecraft;

public final class Reach {
    private Reach() {}

    public static double of(Minecraft client) {
        return client.player.blockInteractionRange();
    }
}
