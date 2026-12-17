package com.autotelly;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** All keybindings live here. Players rebind them in Options > Controls > Key Binds > AutoTelly. */
public final class AutoTellyKeys {
    // Only *defaults*. The real key is whatever the player has bound; Minecraft persists it in options.txt.
    private static final int DEFAULT_TOGGLE_KEY = GLFW.GLFW_KEY_G;
    private static final int DEFAULT_HUD_KEY = GLFW.GLFW_KEY_H;

    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(AutoTellyClient.MOD_ID, "autotelly"));

    public static KeyMapping toggle;
    public static KeyMapping toggleHud;

    public static void register() {
        toggle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autotelly.toggle", InputConstants.Type.KEYSYM, DEFAULT_TOGGLE_KEY, CATEGORY));
        toggleHud = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autotelly.toggle_hud", InputConstants.Type.KEYSYM, DEFAULT_HUD_KEY, CATEGORY));
    }

    private AutoTellyKeys() {}
}
