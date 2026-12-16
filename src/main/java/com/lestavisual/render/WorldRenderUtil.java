package com.lestavisual.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class WorldRenderUtil {

    public static void drawLine3D(WorldRenderContext ctx, Vec3d start, Vec3d end, int color) {
        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;
        Vec3d cam = ctx.camera().getPos();

        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        buffer.vertex(mat, (float) (start.x - cam.x), (float) (start.y - cam.y), (float) (start.z - cam.z)).color(r, g, b, a);
        buffer.vertex(mat, (float) (end.x - cam.x), (float) (end.y - cam.y), (float) (end.z - cam.z)).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public static void drawCircle3D(WorldRenderContext ctx, Vec3d center, double radius, int segments, int color, double tiltX, double tiltZ) {
        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;
        Vec3d cam = ctx.camera().getPos();

        float a = ((color >> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);

        for (int i = 0; i <= segments; i++) {
            double angle = (2.0 * Math.PI * i) / segments;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double oy = ox * tiltX + oz * tiltZ;
            buffer.vertex(mat,
                    (float) (center.x + ox - cam.x),
                    (float) (center.y + oy - cam.y),
                    (float) (center.z + oz - cam.z))
                    .color(r, g, b, a);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public static void drawSphereWire3D(WorldRenderContext ctx, Vec3d center, double radius, int color) {
        drawCircle3D(ctx, center, radius, 14, color, 0.0, 0.0);
        drawCircle3D(ctx, center, radius, 14, color, 1.0, 0.0);
        drawCircle3D(ctx, center, radius, 14, color, 0.0, 1.0);
    }

    public static void drawBoxOutline3D(WorldRenderContext ctx, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color) {
        Vec3d p000 = new Vec3d(minX, minY, minZ);
        Vec3d p100 = new Vec3d(maxX, minY, minZ);
        Vec3d p101 = new Vec3d(maxX, minY, maxZ);
        Vec3d p001 = new Vec3d(minX, minY, maxZ);
        Vec3d p010 = new Vec3d(minX, maxY, minZ);
        Vec3d p110 = new Vec3d(maxX, maxY, minZ);
        Vec3d p111 = new Vec3d(maxX, maxY, maxZ);
        Vec3d p011 = new Vec3d(minX, maxY, maxZ);

        drawLine3D(ctx, p000, p100, color);
        drawLine3D(ctx, p100, p101, color);
        drawLine3D(ctx, p101, p001, color);
        drawLine3D(ctx, p001, p000, color);

        drawLine3D(ctx, p010, p110, color);
        drawLine3D(ctx, p110, p111, color);
        drawLine3D(ctx, p111, p011, color);
        drawLine3D(ctx, p011, p010, color);

        drawLine3D(ctx, p000, p010, color);
        drawLine3D(ctx, p100, p110, color);
        drawLine3D(ctx, p101, p111, color);
        drawLine3D(ctx, p001, p011, color);
    }
}
