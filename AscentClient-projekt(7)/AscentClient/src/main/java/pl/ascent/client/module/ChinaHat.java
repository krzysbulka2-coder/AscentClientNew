package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

public class ChinaHat extends Module {
    private static final int SEGMENTS = 48;

    private final ColorSetting color = add(new ColorSetting("Kolor", 0xA08B5CF6));
    private final NumberSetting radius = add(new NumberSetting("Promień", 0.6, 0.3, 1.2, 0.05));
    private final NumberSetting height = add(new NumberSetting("Wysokość", 0.3, 0.1, 0.8, 0.05));
    private final BoolSetting outline = add(new BoolSetting("Obrys", true));
    private final BoolSetting others = add(new BoolSetting("Inni gracze", false));

    public ChinaHat() { super("ChinaHat", Category.VISUALS); }

    @Override public void onWorldRender(Frame frame) {
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) {
                if (mc.options.getPerspective().isFirstPerson()) continue;
            } else if (!others.value || p.isInvisible()) continue;
            if (p.isAlive()) drawHat(p.getLerpedPos(frame.delta())
                    .add(0, p.getHeight() + 0.02, 0).subtract(frame.cam()));
        }
    }

    private void drawHat(Vec3d base) {
        Vec3d tip = base.add(0, height.value, 0);
        BufferBuilder b = Draw.begin(VertexFormat.DrawMode.TRIANGLES);
        for (int i = 0; i < SEGMENTS; i++) {
            Draw.vertex(b, tip, color.argb());
            Draw.vertex(b, rim(base, i), color.argb((float) i / SEGMENTS));
            Draw.vertex(b, rim(base, i + 1), color.argb((float) (i + 1) / SEGMENTS));
        }
        Draw.end(b, false, false);

        if (!outline.value) return;
        BufferBuilder lines = Draw.beginLines();
        for (int i = 0; i < SEGMENTS; i++) {
            int c = color.argb((float) i / SEGMENTS) | 0xFF000000;
            Draw.line(lines, rim(base, i), rim(base, i + 1), c, c);
        }
        Draw.endLines(lines, 2f, false);
    }

    private Vec3d rim(Vec3d base, int i) {
        double a = Math.PI * 2 * i / SEGMENTS;
        return base.add(Math.cos(a) * radius.value, 0, Math.sin(a) * radius.value);
    }
}
