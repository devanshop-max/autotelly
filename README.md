# AutoTelly (Fabric, Minecraft 26.1.x)

Client-side mod. Press the AutoTelly key (default **G**) to start; press again to stop.
Rebind in Options > Controls > Key Binds > **AutoTelly**. HUD toggle key (default H) is in the same category;
the HUD state is saved to `config/autotelly.json`.

Build: `gradle wrapper --gradle-version 9.4` (once), then `./gradlew build` with JDK 25.
Jar: `build/libs/autotelly-1.0.0.jar`

Stops automatically when: a menu opens / mouse is released, you run out of hotbar blocks, you fall below the bridge,
die, fly, swim, climb, ride, leave the world, or toggle off.
