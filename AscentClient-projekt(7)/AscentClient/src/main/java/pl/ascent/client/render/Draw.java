package pl.ascent.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Rysowanie w swiecie. Wspolrzedne wierzcholkow sa wzgledem kamery. */
public final class Draw {
    private static final Matrix4f viewProjection = new Matrix4f();
    private static Vec3d camPos = Vec3d.ZERO;

    private Draw() {}

    public static void capture(Matrix4f projection, Matrix4f position, Vec3d cam) {
        viewProjection.set(projection).mul(position);
        camPos = cam;
    }

    /** Pozycja w swiecie -> piksele GUI {x, y}; null, gdy punkt jest za kamera. */
    public static float[] project(Vec3d world) {
        Vector4f v = new Vector4f((float) (world.x - camPos.x), (float) (world.y - camPos.y),
                (float) (world.z - camPos.z), 1f);
        viewProjection.transform(v);
        if (v.w <= 0.05f) return null;
        var window = MinecraftClient.getInstance().getWindow();
        return new float[]{
                (v.x / v.w + 1f) * 0.5f * window.getScaledWidth(),
                (1f - v.y / v.w) * 0.5f * window.getScaledHeight()};
    }

    public static BufferBuilder begin(VertexFormat.DrawMode mode) {
        return Tessellator.getInstance().begin(mode, VertexFormats.POSITION_COLOR);
    }

    public static BufferBuilder beginLines() {
        return Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
    }

    public static void vertex(BufferBuilder b, Vec3d p, int argb) {
        b.vertex((float) p.x, (float) p.y, (float) p.z).color(argb);
    }

    public static void line(BufferBuilder b, Vec3d from, Vec3d to, int c1, int c2) {
        Vec3d n = to.subtract(from).normalize();
        b.vertex((float) from.x, (float) from.y, (float) from.z).color(c1)
                .normal((float) n.x, (float) n.y, (float) n.z);
        b.vertex((float) to.x, (float) to.y, (float) to.z).color(c2)
                .normal((float) n.x, (float) n.y, (float) n.z);
    }

    /** Pudełko wokol encji; min to dolny-tylny naroznik wzgledem kamery. */
    public static void boundingBox(Vec3d min, float width, float height, int argb, float lineWidth) {
        double x1 = -width / 2, x2 = width / 2;
        Vec3d[] c = {min.add(x1, 0, x1), min.add(x2, 0, x1), min.add(x2, 0, x2), min.add(x1, 0, x2),
                min.add(x1, height, x1), min.add(x2, height, x1), min.add(x2, height, x2), min.add(x1, height, x2)};
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        BufferBuilder b = beginLines();
        for (int[] e : edges) line(b, c[e[0]], c[e[1]], argb, argb);
        endLines(b, lineWidth, false);
    }

    /** Trójkąt w przestrzeni: środek + a + b. */
    public static void triangle(BufferBuilder b, Vec3d center, Vec3d a, Vec3d c, int inner, int outer) {
        vertex(b, center, inner);
        vertex(b, a, outer);
        vertex(b, c, outer);
    }

    public static void end(BufferBuilder b, boolean throughWalls, boolean glow) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        flush(b, throughWalls, glow);
    }

    public static void endLines(BufferBuilder b, float width, boolean throughWalls) {
        RenderSystem.setShader(ShaderProgramKeys.RENDERTYPE_LINES);
        RenderSystem.lineWidth(width);
        flush(b, throughWalls, false);
        RenderSystem.lineWidth(1f);
    }

    private static void flush(BufferBuilder b, boolean throughWalls, boolean glow) {
        BuiltBuffer built = b.endNullable();
        if (built == null) return;
        RenderSystem.enableBlend();
        if (glow) RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        else RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        if (throughWalls) RenderSystem.disableDepthTest();
        else RenderSystem.enableDepthTest();

        BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
