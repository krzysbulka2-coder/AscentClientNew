package pl.ascent.client.module;

import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Particles extends Module {
    private static final int MAX = 600;

    private final ModeSetting shape = add(new ModeSetting("Kształt",
            "Gwiazda", "Serce", "Kula", "Śnieżka", "Romb", "Trójkąt", "Losowy"));
    private final ModeSetting colorMode = add(new ModeSetting("Kolory", "Jeden", "Tęcza", "Losowy"));
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xFFB794FF));
    private final NumberSetting amount = add(new NumberSetting("Ilość na sekundę", 20, 0, 100, 5));
    private final NumberSetting size = add(new NumberSetting("Rozmiar", 0.15, 0.05, 0.5, 0.05));
    private final NumberSetting life = add(new NumberSetting("Czas życia (s)", 3, 1, 8, 0.5));
    private final NumberSetting radius = add(new NumberSetting("Promień", 5, 1, 16, 1));
    private final BoolSetting glow = add(new BoolSetting("Poświata", true));
    private final BoolSetting onHit = add(new BoolSetting("Wybuch po uderzeniu", true));

    private static class P {
        Vec3d pos, prev, vel;
        int age, maxAge, shape;
        float hue, spin;
        int hueIndex;
    }

    /** Losowe odcienie dla trybu "Losowy" (dobierane raz przy starcie). */
    private final List<P> list = new ArrayList<>();
    private final Random random = new Random();
    private final float[] randomHue = new float[64];
    { for (int i = 0; i < randomHue.length; i++) randomHue[i] = random.nextFloat(); }
    private double pending;

    public Particles() { super("Particles", Category.VISUALS); }

    @Override public void onDisable() { list.clear(); }

    private double spread() { return random.nextDouble() * 2 - 1; }

    private void spawn(Vec3d pos, Vec3d vel, double seconds) {
        if (list.size() >= MAX) return;
        P p = new P();
        p.pos = p.prev = pos;
        p.vel = vel;
        p.maxAge = (int) (seconds * 20);
        p.shape = shape.index == 6 ? random.nextInt(6) : shape.index;
        p.hue = random.nextFloat();
        p.hueIndex = random.nextInt(randomHue.length);
        p.spin = random.nextFloat() * 6.28f;
        list.add(p);
    }

    public void hit(Entity target) {
        if (!enabled || !onHit.value) return;
        Vec3d center = target.getPos().add(0, target.getHeight() / 2, 0);
        for (int i = 0; i < 15; i++) {
            spawn(center, new Vec3d(spread() * 0.15, spread() * 0.15, spread() * 0.15), 1);
        }
    }

    @Override public void onTick() {
        for (P p : list) {
            p.prev = p.pos;
            p.pos = p.pos.add(p.vel);
            p.vel = p.vel.multiply(0.96);
            p.age++;
        }
        list.removeIf(p -> p.age >= p.maxAge);

        pending += amount.value / 20;
        for (; pending >= 1; pending--) {
            spawn(mc.player.getPos().add(spread() * radius.value, random.nextDouble() * 3, spread() * radius.value),
                    new Vec3d(spread() * 0.03, random.nextDouble() * 0.04, spread() * 0.03), life.value);
        }
    }

    @Override public void onWorldRender(Frame frame) {
        Vector3f r = frame.camera().getRotation().transform(new Vector3f(1, 0, 0));
        Vector3f u = frame.camera().getRotation().transform(new Vector3f(0, 1, 0));
        Vec3d right = new Vec3d(r.x, r.y, r.z), up = new Vec3d(u.x, u.y, u.z);

        BufferBuilder b = Draw.begin(VertexFormat.DrawMode.TRIANGLES);
        for (P p : list) {
            float age = (p.age + frame.delta()) / p.maxAge;
            float alpha = Math.min(1f, Math.min(age * 6f, (1f - age) * 2.5f));
            int base = switch (colorMode.index) {
                case 1 -> color.argb(p.hue);                 // tęcza: każda cząsteczka inny odcień
                case 2 -> color.argb(randomHue[p.hueIndex]); // losowy kolor z palety
                default -> color.argb();
            };
            int c = ColorSetting.fade(base, alpha);
            Vec3d center = p.prev.lerp(p.pos, frame.delta()).subtract(frame.cam());
            if (glow.value) {
                shape(b, center, right, up, 2, size.value * 2.5, 0,
                        ColorSetting.fade(c, 0.35f), c & 0xFFFFFF);
            }
            // Serce zostaje pionowo, reszta powoli sie obraca.
            double angle = p.shape == 1 ? 0 : p.spin + (p.age + frame.delta()) * 0.04;
            shape(b, center, right, up, p.shape, size.value, angle, c, c);
        }
        Draw.end(b, false, true);
    }

    /** Rysuje ksztalt (podwojne trojkaty, zeby byl widoczny z obu stron). */
    private static void shape(BufferBuilder b, Vec3d center, Vec3d right, Vec3d up,
                              int s, double size, double angle, int inner, int outer) {
        fan(b, center, right, up, s, size, angle, inner, outer);
        fan(b, center, right, up, s, size, angle, outer, inner);
    }

    /** Wachlarz trojkatow od srodka do konturu ksztaltu. */
    private static void fan(BufferBuilder b, Vec3d center, Vec3d right, Vec3d up,
                            int shape, double size, double angle, int inner, int outer) {
        int n = switch (shape) {
            case 0 -> 10;
            case 3 -> 24;
            case 4 -> 4;
            case 5 -> 3;
            default -> 24;
        };
        double cos = Math.cos(angle) * size, sin = Math.sin(angle) * size;
        Vec3d prev = null;
        for (int i = 0; i <= n; i++) {
            double[] o = outline(shape, i % n, n);
            double x = o[0] * cos - o[1] * sin, y = o[0] * sin + o[1] * cos;
            Vec3d point = center.add(right.multiply(x)).add(up.multiply(y));
            if (prev != null) {
                Draw.vertex(b, center, inner);
                Draw.vertex(b, prev, outer);
                Draw.vertex(b, point, outer);
            }
            prev = point;
        }
    }

    private static double[] outline(int shape, int i, int n) {
        double a = Math.PI * 2 * i / n + Math.PI / 2;
        if (shape == 1) { // serce
            double t = Math.PI * 2 * i / n, s = Math.sin(t);
            return new double[]{s * s * s, (13 * Math.cos(t) - 5 * Math.cos(2 * t)
                    - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 16};
        }
        double r = switch (shape) {
            case 0 -> i % 2 == 0 ? 1 : 0.42;                // gwiazda
            case 3 -> i % 4 == 0 ? 1 : i % 4 == 2 ? 0.45 : 0.2; // sniezka
            default -> 1;
        };
        double wide = shape == 4 ? 0.65 : 1;                // romb
        return new double[]{Math.cos(a) * r * wide, Math.sin(a) * r};
    }
}
