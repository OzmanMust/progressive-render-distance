package com.example.progressiverenderdistance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.multiplayer.ClientLevel;

public final class ProgressiveRenderDistanceClient implements ClientModInitializer {
    private static final int STARTING_RENDER_DISTANCE = 2;

    private static int targetRenderDistance = STARTING_RENDER_DISTANCE;
    private static ClientLevel lastLevel;

    @Override
    public void onInitializeClient() {
        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> {
            Minecraft client = Minecraft.getInstance();

            if (client.level == null || player != client.player) {
                return;
            }

            int maximum = getMaximumRenderDistance(client);
            if (targetRenderDistance < maximum) {
                targetRenderDistance++;
                applyRenderDistance(client);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level != lastLevel) {
                lastLevel = client.level;

                if (client.level != null) {
                    targetRenderDistance = STARTING_RENDER_DISTANCE;
                    applyRenderDistance(client);
                }
            }

            // Keep the setting locked while a world is open.
            if (client.level != null
                    && client.options.renderDistance().get() != targetRenderDistance) {
                applyRenderDistance(client);
            }
        });
    }

    private static int getMaximumRenderDistance(Minecraft client) {
        OptionInstance<Integer> renderDistance = client.options.renderDistance();
        OptionInstance.IntRangeBase range = (OptionInstance.IntRangeBase) renderDistance.values();
        return range.maxInclusive();
    }

    private static void applyRenderDistance(Minecraft client) {
        int maximum = getMaximumRenderDistance(client);
        int value = Math.max(STARTING_RENDER_DISTANCE,
                Math.min(targetRenderDistance, maximum));

        targetRenderDistance = value;
        client.options.renderDistance().set(value);
    }
}
