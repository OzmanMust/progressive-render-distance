
package com.example.progressiverenderdistance;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class ProgressiveRenderDistanceClient implements ClientModInitializer {

    private static final int STARTING_DISTANCE = 2;
    private static final int MAX_DISTANCE = 32;

    private static int renderDistance = STARTING_DISTANCE;
    private static boolean wasInWorld = false;

    @Override
    public void onInitializeClient() {

        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> {
            Minecraft client = Minecraft.getInstance();

            if (client.player != player || client.level == null) {
                return;
            }

            renderDistance = Math.min(renderDistance + 1, MAX_DISTANCE);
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

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("progressive_render_distance", "hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();

                    if (client.player == null || client.gui.hud.isHidden()) {
                        return;
                    }

                    int x = 8;
                    int y = 8;
                    int width = 120;
                    int height = 8;

                    float progress = (float) renderDistance / MAX_DISTANCE;
                    int filledWidth = (int) (width * progress);

                    // Background panel
                    graphics.fill(x - 4, y - 4, x + width + 4, y + 30, 0xAA000000);

                    // Title
                    graphics.text(
                            client.font,
                            "Render Distance: " + renderDistance + "/" + MAX_DISTANCE,
                            x,
                            y,
                            0xFFFFFFFF,
                            true
                    );

                    // Bar background
                    graphics.fill(
                            x,
                            y + 15,
                            x + width,
                            y + 15 + height,
                            0xFF444444
                    );

                    // Progress
                    graphics.fill(
                            x,
                            y + 15,
                            x + filledWidth,
                            y + 15 + height,
                            0xFF35D05B
                    );
                }
        );
    }

    private static void applyDistance(Minecraft client) {
        renderDistance = Math.max(
                STARTING_DISTANCE,
                Math.min(renderDistance, MAX_DISTANCE)
        );

        client.options.renderDistance().set(renderDistance);
    }
}
