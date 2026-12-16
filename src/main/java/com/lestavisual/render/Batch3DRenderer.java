package com.lestavisual.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class Batch3DRenderer {
    private static class Line {
        float x1, y1, z1, x2, y2, z2;
        int color;
        Line(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
            this.x1 = x1; this.y1 = y1; this.z1 = z1;
            this.x2 = x2; this.y2 = y2; this.z2 = z2;
            this.color = color;
        }
    }

    private static class Tri {
        float x1, y1, z1, x2, y2, z2, x3, y3, z3;
        int color;
        Tri(float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int color) {
            this.x1 = x1; this.y1 = y1; this.z1 = z1;
            this.x2 = x2; this.y2 = y2; this.z2 = z2;
            this.x3 = x3; this.y3 = y3; this.z3 = z3;
            this.color = color;
        }
    }

    private static final List<Line> lines = new ArrayList<>(1024);
    private static final List<Tri> tris = new ArrayList<>(1024);

    public static void clear() {
        lines.clear();
        tris.clear();
    }

    public static void addLine(Vec3d a, Vec3d b, int color) {
        lines.add(new Line((float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, color));
    }

    public static void addTri(Vec3d a, Vec3d b, Vec3d c, int color) {
        tris.add(new Tri((float) a.x, (float) a.y, (float) a.z,
                (float) b.x, (float) b.y, (float) b.z,
                (float) c.x, (float) c.y, (float) c.z, color));
    }

    public static void addQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        addTri(a, b, c, color);
        addTri(a, c, d, color);
    }

    public static void addCircle(Vec3d center, double radius, int segments, int color, double tiltX, double tiltZ) {
        Vec3d prev = null;
        for (int i = 0; i <= segments; i++) {
            double angle = (2.0 * Math.PI * i) / segments;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double oy = ox * tiltX + oz * tiltZ;
            Vec3d curr = new Vec3d(center.x + ox, center.y + oy, center.z + oz);
            if (prev != null) {
                addLine(prev, curr, color);
            }
            prev = curr;
        }
    }

    public static void addOctahedron(Vec3d center, double rx, double ry, double rotY, int fillColor, int edgeColor) {
        Vec3d top = center.add(0, ry, 0);
        Vec3d bot = center.add(0, -ry, 0);
        Vec3d[] ring = new Vec3d[4];
        for (int i = 0; i < 4; i++) {
            double a = rotY + (Math.PI * 0.5 * i);
            ring[i] = center.add(Math.cos(a) * rx, 0, Math.sin(a) * rx);
        }
        for (int i = 0; i < 4; i++) {
            Vec3d p1 = ring[i];
            Vec3d p2 = ring[(i + 1) % 4];
            addTri(top, p1, p2, fillColor);
            addTri(bot, p2, p1, fillColor);
            addLine(top, p1, edgeColor);
            addLine(bot, p1, edgeColor);
            addLine(p1, p2, edgeColor);
        }
    }

    public static void addBoxFilled(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int fillColor, int edgeColor) {
        Vec3d p000 = new Vec3d(minX, minY, minZ);
        Vec3d p100 = new Vec3d(maxX, minY, minZ);
        Vec3d p101 = new Vec3d(maxX, minY, maxZ);
        Vec3d p001 = new Vec3d(minX, minY, maxZ);
        Vec3d p010 = new Vec3d(minX, maxY, minZ);
        Vec3d p110 = new Vec3d(maxX, maxY, minZ);
        Vec3d p111 = new Vec3d(maxX, maxY, maxZ);
        Vec3d p011 = new Vec3d(minX, maxY, maxZ);

        if ((fillColor >>> 24) > 0) {
            addQuad(p000, p100, p110, p010, fillColor);
            addQuad(p100, p101, p111, p110, fillColor);
            addQuad(p101, p001, p011, p111, fillColor);
            addQuad(p001, p000, p010, p011, fillColor);
            addQuad(p010, p110, p111, p011, fillColor);
            addQuad(p000, p001, p101, p100, fillColor);
        }

        if ((edgeColor >>> 24) > 0) {
            addLine(p000, p100, edgeColor); addLine(p100, p101, edgeColor);
            addLine(p101, p001, edgeColor); addLine(p001, p000, edgeColor);
            addLine(p010, p110, edgeColor); addLine(p110, p111, edgeColor);
            addLine(p111, p011, edgeColor); addLine(p011, p010, edgeColor);
            addLine(p000, p010, edgeColor); addLine(p100, p110, edgeColor);
            addLine(p101, p111, edgeColor); addLine(p001, p011, edgeColor);
        }
    }

    public static void flush(WorldRenderContext ctx) {
        if (lines.isEmpty() && tris.isEmpty()) return;
        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        float cx = (float) cam.x, cy = (float) cam.y, cz = (float) cam.z;
        Matrix4f mat = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tessellator = Tessellator.getInstance();

        if (!tris.isEmpty()) {
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
            for (Tri t : tris) {
                float a = ((t.color >> 24) & 0xFF) / 255f;
                float r = ((t.color >> 16) & 0xFF) / 255f;
                float g = ((t.color >> 8) & 0xFF) / 255f;
                float b = (t.color & 0xFF) / 255f;
                buffer.vertex(mat, t.x1 - cx, t.y1 - cy, t.z1 - cz).color(r, g, b, a);
                buffer.vertex(mat, t.x2 - cx, t.y2 - cy, t.z2 - cz).color(r, g, b, a);
                buffer.vertex(mat, t.x3 - cx, t.y3 - cy, t.z3 - cz).color(r, g, b, a);
            }
            BuiltBuffer built = buffer.endNullable();
            if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        }

        if (!lines.isEmpty()) {
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
            for (Line l : lines) {
                float a = ((l.color >> 24) & 0xFF) / 255f;
                float r = ((l.color >> 16) & 0xFF) / 255f;
                float g = ((l.color >> 8) & 0xFF) / 255f;
                float b = (l.color & 0xFF) / 255f;
                buffer.vertex(mat, l.x1 - cx, l.y1 - cy, l.z1 - cz).color(r, g, b, a);
                buffer.vertex(mat, l.x2 - cx, l.y2 - cy, l.z2 - cz).color(r, g, b, a);
            }
            BuiltBuffer built = buffer.endNullable();
            if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        }

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        clear();
    }
}
