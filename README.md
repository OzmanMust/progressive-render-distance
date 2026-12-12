# Progressive Render Distance

A client-side Fabric mod for Minecraft 26.3.

## Behavior

- Sets render distance to 2 chunks when a world is entered.
- Increases render distance by 1 chunk for each successfully broken block.
- Stops increasing at the maximum render distance allowed by the current Minecraft options.
- Re-applies the earned render distance while a world is open, preventing manual changes from sticking.
- Resets progress to 2 chunks when entering another world.

## Requirements

- Minecraft Java Edition 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API for 26.3
- Java 25

## Build

Run `gradle build` with Gradle 9.8.2 and Java 25. The mod JAR is generated in `build/libs/`.
