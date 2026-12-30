package com.example.auroravisuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class AuroraSkyRenderer {

    public static void render(WorldRenderContext context) {
        if (!AuroraVisualsClient.auroraEnabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        float time = (client.world.getTime() + context.tickCounter().getTickDelta(false)) * 0.02f;

        matrices.push();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        int segments = 64;
        float radius = 140.0f;
        float baseHeight = 85.0f;
        float auroraHeight = 45.0f;

        for (int i = 0; i <= segments; i++) {
            float angle = (float) (i / (double) segments * Math.PI * 2.0);
            float wave = (float) Math.sin(angle * 4.0 + time) * 14.0f
                       + (float) Math.cos(angle * 7.0 - time * 0.7) * 6.0f;

            float x = (float) Math.cos(angle) * (radius + wave);
            float z = (float) Math.sin(angle) * (radius + wave);

            float shift = (float) (0.5 + 0.5 * Math.sin(angle * 3.0 + time * 0.8));
            float r = 0.1f + 0.35f * shift;
            float g = 0.9f - 0.35f * shift;
            float b = 0.55f + 0.4f * shift;

            float alphaBottom = 0.42f * (0.6f + 0.4f * (float) Math.sin(angle * 5.0 + time));
            float alphaTop = 0.0f;

            buffer.vertex(matrix, x, baseHeight + wave * 0.3f, z).color(r, g, b, alphaBottom);
            buffer.vertex(matrix, x, baseHeight + auroraHeight + wave * 0.5f, z).color(r, g * 0.5f, Math.min(1.0f, b + 0.2f), alphaTop);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        matrices.pop();
    }
}
