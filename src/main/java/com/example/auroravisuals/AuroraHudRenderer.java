package com.example.auroravisuals;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public class AuroraHudRenderer {

    public static void register() {
        HudRenderCallback.EVENT.register(AuroraHudRenderer::render);
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        if (!AuroraVisualsClient.hudEnabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        TextRenderer tr = client.textRenderer;
        List<String> lines = new ArrayList<>();

        lines.add("§b§lAurora Visuals §7| §f" + client.getCurrentFps() + " FPS");
        if (AuroraVisualsClient.auroraEnabled)     lines.add("§a• §fCustom Sky");
        if (AuroraVisualsClient.fullbrightEnabled) lines.add("§a• §fFullbright");
        if (AuroraVisualsClient.autoSprintEnabled) lines.add("§a• §fAutoSprint");
        if (AuroraVisualsClient.noHurtCamEnabled)  lines.add("§a• §fNoHurtCam");

        int x = 6;
        int y = 6;
        int lineHeight = 11;
        int maxWidth = 0;

        for (String line : lines) {
            int w = tr.getWidth(line);
            if (w > maxWidth) maxWidth = w;
        }

        context.fill(x - 3, y - 3, x + maxWidth + 4, y + (lines.size() * lineHeight) + 1, 0x88000000);

        for (int i = 0; i < lines.size(); i++) {
            context.drawTextWithShadow(tr, lines.get(i), x, y + (i * lineHeight), 0xFFFFFF);
        }
    }
}
