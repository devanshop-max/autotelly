package com.autotelly;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

import java.util.List;

public final class AutoTellyHud {
    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(AutoTellyClient.MOD_ID, "status"), AutoTellyHud::extract);
    }

    private static void extract(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        AutoTellyConfig cfg = AutoTellyConfig.get();
        if (!cfg.hudEnabled || mc.player == null || mc.options.hideGui) return;

        boolean on = TellyController.isActive();
        Direction d = TellyController.direction(mc);
        List<String> lines = List.of(
                "AutoTelly: " + (on ? "ON" : "OFF"),
                "Facing: " + d.getName().toUpperCase() + " (" + axis(d) + ")",
                "Blocks: " + TellyController.countBlocks(mc.player),
                "Status: " + TellyController.status());

        Font font = mc.font;
        int w = 0;
        for (String s : lines) w = Math.max(w, font.width(s));
        int x = cfg.hudX, y = cfg.hudY, lh = 10;

        g.fill(x - 3, y - 3, x + w + 3, y + lines.size() * lh + 1, 0x90000000);
        for (int i = 0; i < lines.size(); i++) {
            int color = (i == 0) ? (on ? 0xFF55FF55 : 0xFFFF5555) : 0xFFFFFFFF;
            g.text(font, lines.get(i), x, y + i * lh, color, true);
        }
    }

    private static String axis(Direction d) {
        return (d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? "+" : "-") + d.getAxis().getName().toUpperCase();
    }

    private AutoTellyHud() {}
}
