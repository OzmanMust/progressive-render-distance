
package com.example.progressiverenderdistance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.client.Minecraft;

public class ProgressiveRenderDistanceClient implements ClientModInitializer {

    private static final int STARTING_DISTANCE = 2;
    private static int renderDistance = STARTING_DISTANCE;
    private static boolean wasInWorld = false;

    @Override
    public void onInitializeClient() {

        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> {
            Minecraft client = Minecraft.getInstance();

            if (client.player != player || client.level == null) {
                return;
            }

            renderDistance++;
            applyDistance(client);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.level != null && !wasInWorld) {
                renderDistance = STARTING_DISTANCE;
                applyDistance(client);
                wasInWorld = true;
            }

            if (client.level == null) {
                wasInWorld = false;
            }

            if (client.level != null &&
                    client.options.renderDistance().get() != renderDistance) {
                applyDistance(client);
            }
        });
    }

    private static void applyDistance(Minecraft client) {
        renderDistance = Math.min(renderDistance, 32);
        client.options.renderDistance().set(renderDistance);
    }
}
