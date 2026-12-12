
package com.example.gravityswitch;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import java.util.concurrent.ThreadLocalRandom;

public class GravitySwitchClient implements ClientModInitializer {

    private static final int SWITCH_TIME = 60 * 20;
    private static final int MAX_TIME = SWITCH_TIME;

    private static final String[] DIRECTIONS = {
        "DOWN", "UP", "NORTH", "SOUTH", "WEST", "EAST"
    };

    private static int ticksRemaining = SWITCH_TIME;
    private static int currentDirection = 0;
    private static boolean wasInWorld = false;

    @Override
    public void onInitializeClient() {

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null || client.level == null) {
                wasInWorld = false;
                return;
            }

            if (!wasInWorld) {
                wasInWorld = true;
                currentDirection = 0;
                ticksRemaining = SWITCH_TIME;
                setGravity(client, currentDirection);
            }

            ticksRemaining--;

            if (ticksRemaining <= 0) {

                int nextDirection;

                do {
                    nextDirection = ThreadLocalRandom.current().nextInt(6);
                } while (nextDirection == currentDirection);

                currentDirection = nextDirection;
                ticksRemaining = SWITCH_TIME;

                setGravity(client, currentDirection);
            }
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("gravity_switch", "hud"),
            (graphics, deltaTracker) -> {

                Minecraft client = Minecraft.getInstance();

                if (client.player == null || client.gui.hud.isHidden()) {
                    return;
                }

                int seconds = (ticksRemaining + 19) / 20;

                int x = 8;
                int y = 8;
                int width = 120;

                float progress = (float) ticksRemaining / MAX_TIME;
                int filled = (int) (width * progress);

                graphics.fill(
                    x - 4, y - 4,
                    x + width + 4, y + 49,
                    0xAA000000
                );

                graphics.text(
                    client.font,
                    "GRAVITY SWITCH",
                    x, y,
                    0xFFFFFFFF, true
                );

                graphics.text(
                    client.font,
                    "Direction: " + DIRECTIONS[currentDirection],
                    x, y + 12,
                    0xFF55DDFF, true
                );

                graphics.text(
                    client.font,
                    "Next switch: " + seconds + "s",
                    x, y + 24,
                    0xFFFFFFFF, true
                );

                graphics.fill(
                    x, y + 38,
                    x + width, y + 45,
                    0xFF444444
                );

                graphics.fill(
                    x, y + 38,
                    x + filled, y + 45,
                    0xFF35D05B
                );
            }
        );
    }

    private static void setGravity(Minecraft client, int direction) {

        if (client.player != null && client.player.connection != null) {

            client.player.connection.sendCommand(
                "attribute @s gravity_changer:gravity_direction base set " + direction
            );
        }
    }
}
