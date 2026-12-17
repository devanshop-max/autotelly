package com.autotelly;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class AutoTellyClient implements ClientModInitializer {
    public static final String MOD_ID = "autotelly";

    @Override
    public void onInitializeClient() {
        AutoTellyConfig.load();
        AutoTellyKeys.register();
        AutoTellyHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(AutoTellyClient::onTick);
    }

    private static void onTick(Minecraft mc) {
        while (AutoTellyKeys.toggleHud.consumeClick()) {
            AutoTellyConfig cfg = AutoTellyConfig.get();
            cfg.hudEnabled = !cfg.hudEnabled;
            AutoTellyConfig.save();
        }
        // Keys never fire while a screen is open, but check anyway so we can never toggle from a menu.
        while (AutoTellyKeys.toggle.consumeClick()) {
            if (mc.screen == null) TellyController.toggle(mc);
        }
        TellyController.tick(mc);
    }
}
