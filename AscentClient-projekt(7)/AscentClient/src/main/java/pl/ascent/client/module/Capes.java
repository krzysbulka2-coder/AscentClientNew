package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

/**
 * Pelerynka z 6 paneli, rysowana na plecach gracza. Kolory: góra/dół wg wybranej palety;
 * tryb "Tęcza" zmienia odcień w czasie, "Kolor" używa wybranego koloru z ustawienia.
 */
public class Capes extends Module {
    private final ModeSetting theme = add(new ModeSetting("Motyw",
            "Fiolet", "Niebieski", "Czerwony", "Zielony", "Złoty", "Różowy", "Tęcza", "Własny"));
    private final ColorSetting custom = add(new ColorSetting("Kolor własny", 0xFF22D3EE));
    private final NumberSetting width = add(new NumberSetting("Szerokość", 0.42, 0.2, 0.8, 0.02));
    private final NumberSetting length = add(new NumberSetting("Długość", 0.9, 0.4, 1.4, 0.05));
    private final NumberSetting wave = add(new NumberSetting("Faluje", 0.08, 0, 0.3, 0.01));
    private final BoolSetting glow = add(new BoolSetting("Poświata", true));
    private final BoolSetting others = add(new BoolSetting("Inni gracze", false));

    private static final int[][] THEMES = {
            {0x8B5CF6, 0x4C1D95}, {0x38BDF8, 0x1E3A8A}, {0xEF4444, 0x7F1D1D}, {0x22C55E, 0x14532D},
            {0xFBBF24, 0x92400E}, {0xF472B6, 0x831843}};

    public Capes() { super("Capes", Category.VISUALS); }

    @Override public void onWorldRender(Frame frame) {
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) {
                if (mc.options.getPerspective().isFirstPerson()) continue;
            } else if (!others.value || p.isInvisible()) continue;
            if (p.isAlive()) draw(p, frame);
        }
    }

    private void draw(AbstractClientPlayerEntity p, Frame frame) {
        Vec3d feet = p.getLerpedPos(frame.delta()).subtract(frame.cam());
        float yaw = (float) Math.toRadians(p.getBodyYaw());
        // prawo gracza w poziomie: obroc os X o yaw wokol Y
        Vec3d right = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d back = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        double topY = p.getHeight() - 0.18, bottomY = topY - length.value;
        double half = width.value / 2;
        long t = System.currentTimeMillis();

        int c1, c2;
        if (theme.index == 6) {
            c1 = 0xFF000000 | java.awt.Color.HSBtoRGB((t % 5000L) / 5000f, 0.75f, 1f);
            c2 = 0xFF000000 | java.awt.Color.HSBtoRGB(((t + 1800L) % 5000L) / 5000f, 0.75f, 0.55f);
        } else if (theme.index == 7) {
            c1 = custom.argb() | 0xFF000000;
            c2 = c1 & 0xFF7F7F7F | 0xFF000000;
        } else {
            c1 = 0xFF000000 | THEMES[theme.index][0];
            c2 = 0xFF000000 | THEMES[theme.index][1];
        }

        BufferBuilder b = Draw.begin(VertexFormat.DrawMode.QUADS);
        int seg = 6;
        for (int i = 0; i < seg; i++) {
            double t0 = (double) i / seg, t1 = (double) (i + 1) / seg;
            double off0 = Math.sin(t * 0.004 + t0 * 6) * wave.value;
            double off1 = Math.sin(t * 0.004 + t1 * 6) * wave.value;
            Vec3d a0 = feet.add(0, topY, 0).add(right.multiply(-half)).add(back.multiply(0.14));
            Vec3d a1 = feet.add(0, topY, 0).add(right.multiply(half)).add(back.multiply(0.14));
            Vec3d b0 = feet.add(0, bottomY, 0).add(right.multiply(-half * 0.92)).add(back.multiply(0.14 + 0.12 + off0));
            Vec3d b1 = feet.add(0, bottomY, 0).add(right.multiply(half * 0.92)).add(back.multiply(0.14 + 0.12 + off1));
            // rysujemy pas pionowy miedzy t0..t1 (przyblizone jako prostokaty u gory i na dole)
            Vec3d m0 = a0.lerp(b0, t0), m1 = a1.lerp(b1, t0), n0 = a0.lerp(b0, t1), n1 = a1.lerp(b1, t1);
            int ca = blend(c1, c2, (float) t0), cb = blend(c1, c2, (float) t1);
            Draw.vertex(b, m0, ca); Draw.vertex(b, m1, ca); Draw.vertex(b, n1, cb); Draw.vertex(b, n0, cb);
            // tylna strona (widoczna od srodka), zeby nie znikala
            Draw.vertex(b, n0, cb); Draw.vertex(b, n1, cb); Draw.vertex(b, m1, ca); Draw.vertex(b, m0, ca);
        }
        Draw.end(b, false, glow.value);
    }

    private static int blend(int a, int b, float t) {
        int r = Math.round((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = Math.round((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
