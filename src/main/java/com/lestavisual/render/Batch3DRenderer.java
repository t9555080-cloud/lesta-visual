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

    // Две очереди: с depthTest (для красивых 3D-моделей шляп/крыльев) и поверх мира (для ESP/эффектов)
    private static final List<Line> depthLines = new ArrayList<>(1024);
    private static final List<Tri> depthTris = new ArrayList<>(2048);

    private static final List<Line> overlayLines = new ArrayList<>(1024);
    private static final List<Tri> overlayTris = new ArrayList<>(1024);

    public static void clear() {
        depthLines.clear();
        depthTris.clear();
        overlayLines.clear();
        overlayTris.clear();
    }

    // Вращение локальной точки вокруг головы/тела игрока (yaw и pitch в радианах)
    public static Vec3d transformLocal(Vec3d origin, double lx, double ly, double lz, double yawRad, double pitchRad) {
        // Наклон по pitch (вокруг оси X)
        double cosP = Math.cos(pitchRad);
        double sinP = Math.sin(pitchRad);
        double y1 = ly * cosP - lz * sinP;
        double z1 = ly * sinP + lz * cosP;

        // Поворот по yaw (вокруг оси Y, Minecraft yaw: 0 = +Z)
        double cosY = Math.cos(yawRad);
        double sinY = Math.sin(yawRad);
        double wx = lx * cosY - z1 * sinY;
        double wz = lx * sinY + z1 * cosY;

        return new Vec3d(origin.x + wx, origin.y + y1, origin.z + wz);
    }

    public static void addLine(Vec3d a, Vec3d b, int color, boolean depth) {
        Line l = new Line((float) a.x, (float) a.y, (float) a.z, (float) b.x, (float) b.y, (float) b.z, color);
        if (depth) depthLines.add(l); else overlayLines.add(l);
    }

    public static void addTri(Vec3d a, Vec3d b, Vec3d c, int color, boolean depth) {
        Tri t = new Tri((float) a.x, (float) a.y, (float) a.z,
                (float) b.x, (float) b.y, (float) b.z,
                (float) c.x, (float) c.y, (float) c.z, color);
        if (depth) depthTris.add(t); else overlayTris.add(t);
    }

    public static void addQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color, boolean depth) {
        addTri(a, b, c, color, depth);
        addTri(a, c, d, color, depth);
    }

    // Удобные перегрузки для ESP (поверх мира)
    public static void addLine(Vec3d a, Vec3d b, int color) { addLine(a, b, color, false); }
    public static void addTri(Vec3d a, Vec3d b, Vec3d c, int color) { addTri(a, b, c, color, false); }
    public static void addQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) { addQuad(a, b, c, d, color, false); }

    public static void addCircle(Vec3d center, double radius, int segments, int color, double tiltX, double tiltZ) {
        Vec3d prev = null;
        for (int i = 0; i <= segments; i++) {
            double angle = (2.0 * Math.PI * i) / segments;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double oy = ox * tiltX + oz * tiltZ;
            Vec3d curr = new Vec3d(center.x + ox, center.y + oy, center.z + oz);
            if (prev != null) addLine(prev, curr, color, false);
            prev = curr;
        }
    }

    public static void addOctahedron(Vec3d center, double rx, double ry, double rotY, int fillColor, int edgeColor, boolean depth) {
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
            addTri(top, p1, p2, fillColor, depth);
            addTri(bot, p2, p1, fillColor, depth);
            if ((edgeColor >>> 24) > 0) {
                addLine(top, p1, edgeColor, depth);
                addLine(bot, p1, edgeColor, depth);
                addLine(p1, p2, edgeColor, depth);
            }
        }
    }

    public static void addOctahedron(Vec3d center, double rx, double ry, double rotY, int fillColor, int edgeColor) {
        addOctahedron(center, rx, ry, rotY, fillColor, edgeColor, false);
    }

    // 3D конус / усечённый конус в локальной системе координат (для шляп, рогов, цилиндров)
    public static void addFrustumLocal(Vec3d origin, double yawRad, double pitchRad,
                                       double cx, double cyBot, double cz, double rBot,
                                       double topOffX, double cyTop, double topOffZ, double rTop,
                                       int segs, int fillBot, int fillTop, int edgeColor, boolean depth) {
        Vec3d[] bot = new Vec3d[segs];
        Vec3d[] top = new Vec3d[segs];
        for (int i = 0; i < segs; i++) {
            double a = (2.0 * Math.PI * i) / segs;
            double ca = Math.cos(a), sa = Math.sin(a);
            bot[i] = transformLocal(origin, cx + ca * rBot, cyBot, cz + sa * rBot, yawRad, pitchRad);
            top[i] = transformLocal(origin, cx + topOffX + ca * rTop, cyTop, cz + topOffZ + sa * rTop, yawRad, pitchRad);
        }
        for (int i = 0; i < segs; i++) {
            int next = (i + 1) % segs;
            int sideCol = (i % 2 == 0) ? fillBot : fillTop;
            if (rTop > 0.002) {
                addQuad(bot[i], bot[next], top[next], top[i], sideCol, depth);
            } else {
                addTri(bot[i], bot[next], top[0], sideCol, depth);
            }
            if ((edgeColor >>> 24) > 0) {
                addLine(bot[i], bot[next], edgeColor, depth);
                if (rTop > 0.002) addLine(top[i], top[next], edgeColor, depth);
            }
        }
    }

    // Настоящий объёмный 3D-тор (для Нимба Ангела)
    public static void addTorusLocal(Vec3d origin, double yawRad, double pitchRad,
                                     double cy, double majorR, double minorR,
                                     int majorSegs, int minorSegs, int fillColor, int edgeColor, boolean depth) {
        Vec3d[][] grid = new Vec3d[majorSegs][minorSegs];
        for (int i = 0; i < majorSegs; i++) {
            double u = (2.0 * Math.PI * i) / majorSegs;
            double cu = Math.cos(u), su = Math.sin(u);
            for (int j = 0; j < minorSegs; j++) {
                double v = (2.0 * Math.PI * j) / minorSegs;
                double cv = Math.cos(v), sv = Math.sin(v);
                double r = majorR + minorR * cv;
                grid[i][j] = transformLocal(origin, r * cu, cy + minorR * sv, r * su, yawRad, pitchRad);
            }
        }
        for (int i = 0; i < majorSegs; i++) {
            int ni = (i + 1) % majorSegs;
            for (int j = 0; j < minorSegs; j++) {
                int nj = (j + 1) % minorSegs;
                addQuad(grid[i][j], grid[ni][j], grid[ni][nj], grid[i][nj], fillColor, depth);
            }
            if ((edgeColor >>> 24) > 0) {
                addLine(grid[i][0], grid[ni][0], edgeColor, depth);
            }
        }
    }

    // 3D-параллелепипед в локальных координатах (для катан, наушников, деталей)
    public static void addLocalBox(Vec3d origin, double yawRad, double pitchRad,
                                   double minX, double minY, double minZ,
                                   double maxX, double maxY, double maxZ,
                                   int fillColor, int edgeColor, boolean depth) {
        Vec3d p000 = transformLocal(origin, minX, minY, minZ, yawRad, pitchRad);
        Vec3d p100 = transformLocal(origin, maxX, minY, minZ, yawRad, pitchRad);
        Vec3d p101 = transformLocal(origin, maxX, minY, maxZ, yawRad, pitchRad);
        Vec3d p001 = transformLocal(origin, minX, minY, maxZ, yawRad, pitchRad);
        Vec3d p010 = transformLocal(origin, minX, maxY, minZ, yawRad, pitchRad);
        Vec3d p110 = transformLocal(origin, maxX, maxY, minZ, yawRad, pitchRad);
        Vec3d p111 = transformLocal(origin, maxX, maxY, maxZ, yawRad, pitchRad);
        Vec3d p011 = transformLocal(origin, minX, maxY, maxZ, yawRad, pitchRad);

        if ((fillColor >>> 24) > 0) {
            addQuad(p000, p100, p110, p010, fillColor, depth);
            addQuad(p100, p101, p111, p110, fillColor, depth);
            addQuad(p101, p001, p011, p111, fillColor, depth);
            addQuad(p001, p000, p010, p011, fillColor, depth);
            addQuad(p010, p110, p111, p011, fillColor, depth);
            addQuad(p000, p001, p101, p100, fillColor, depth);
        }
        if ((edgeColor >>> 24) > 0) {
            addLine(p000, p100, edgeColor, depth); addLine(p100, p101, edgeColor, depth);
            addLine(p101, p001, edgeColor, depth); addLine(p001, p000, edgeColor, depth);
            addLine(p010, p110, edgeColor, depth); addLine(p110, p111, edgeColor, depth);
            addLine(p111, p011, edgeColor, depth); addLine(p011, p010, edgeColor, depth);
            addLine(p000, p010, edgeColor, depth); addLine(p100, p110, edgeColor, depth);
            addLine(p101, p111, edgeColor, depth); addLine(p001, p011, edgeColor, depth);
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
            addQuad(p000, p100, p110, p010, fillColor, false);
            addQuad(p100, p101, p111, p110, fillColor, false);
            addQuad(p101, p001, p011, p111, fillColor, false);
            addQuad(p001, p000, p010, p011, fillColor, false);
            addQuad(p010, p110, p111, p011, fillColor, false);
            addQuad(p000, p001, p101, p100, fillColor, false);
        }
        if ((edgeColor >>> 24) > 0) {
            addLine(p000, p100, edgeColor, false); addLine(p100, p101, edgeColor, false);
            addLine(p101, p001, edgeColor, false); addLine(p001, p000, edgeColor, false);
            addLine(p010, p110, edgeColor, false); addLine(p110, p111, edgeColor, false);
            addLine(p111, p011, edgeColor, false); addLine(p011, p010, edgeColor, false);
            addLine(p000, p010, edgeColor, false); addLine(p100, p110, edgeColor, false);
            addLine(p101, p111, edgeColor, false); addLine(p001, p011, edgeColor, false);
        }
    }

    public static void flush(WorldRenderContext ctx) {
        if (depthLines.isEmpty() && depthTris.isEmpty() && overlayLines.isEmpty() && overlayTris.isEmpty()) return;
        MatrixStack matrices = ctx.matrixStack();
        if (matrices == null) return;

        Vec3d cam = ctx.camera().getPos();
        float cx = (float) cam.x, cy = (float) cam.y, cz = (float) cam.z;
        Matrix4f mat = matrices.peek().getPositionMatrix();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        // 1. Сначала рисуем 3D-модели с честной глубиной (шляпы, крылья, катаны)
        RenderSystem.enableDepthTest();
        drawBatch(mat, cx, cy, cz, depthTris, depthLines);

        // 2. Затем рисуем ESP / 3D-эффекты поверх мира
        RenderSystem.disableDepthTest();
        drawBatch(mat, cx, cy, cz, overlayTris, overlayLines);

        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        clear();
    }

    private static void drawBatch(Matrix4f mat, float cx, float cy, float cz, List<Tri> tris, List<Line> lines) {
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
    }
}
