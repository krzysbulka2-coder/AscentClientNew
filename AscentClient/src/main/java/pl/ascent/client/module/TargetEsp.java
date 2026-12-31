package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

/** Podswietla cel (gracza, ktorego bijesz). Styl: Kryształ / Kula / Krąg. */
public class TargetEsp extends Module {
    private final ModeSetting style = add(new ModeSetting("Styl", "Kryształ", "Kula", "Krąg"));
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xFFD95CE8));
    private final BoolSetting auto = add(new BoolSetting("Zaznaczony gracz", true));
    public static AbstractClientPlayerEntity target;

    public TargetEsp() { super("TargetESP", Category.VISUALS); }

    /** Ustawia cel podswietlenia (wolane z KillAury / TriggerBota). */
    public static void setTarget(net.minecraft.entity.LivingEntity e) {
        target = e instanceof AbstractClientPlayerEntity p ? p : null;
    }

    @Override public void onWorldRender(Frame frame) {
        AbstractClientPlayerEntity t = target;
        if (t == null || !t.isAlive()) return;
        Vec3d c = t.getLerpedPos(frame.delta()).add(0, t.getHeight() / 2, 0).subtract(frame.cam());
        double r = 0.55 + Math.sin(System.currentTimeMillis() / 400.0) * 0.05;
        double rot = (System.currentTimeMillis() % 4000) / 4000.0 * 6.28;
        BufferBuilder b = Draw.begin(VertexFormat.DrawMode.TRIANGLES);
        if (style.index == 0) { // krysztal: dwa ostroslupy
            Vec3d top = c.add(0, r, 0), bottom = c.add(0, -r, 0);
            for (int i = 0; i < 4; i++) {
                double a0 = rot + i * 1.5708, a1 = a0 + 1.5708;
                Vec3d p0 = c.add(Math.cos(a0) * r * 0.6, 0, Math.sin(a0) * r * 0.6);
                Vec3d p1 = c.add(Math.cos(a1) * r * 0.6, 0, Math.sin(a1) * r * 0.6);
                Draw.triangle(b, top, p0, p1, color.argb(), color.argb() | 0xFF000000);
                Draw.triangle(b, bottom, p1, p0, color.argb(), color.argb());
            }
        } else { // kula / krąg
            int seg = 24;
            for (int i = 0; i < seg; i++) {
                double a0 = rot + i * 6.283 / seg, a1 = rot + (i + 1) * 6.283 / seg;
                Vec3d p0 = c.add(Math.cos(a0) * r * 0.4, Math.sin(a0) * r * 0.4, Math.sin(a0) * r * 0.2);
                Vec3d p1 = c.add(Math.cos(a1) * r * 0.4, Math.sin(a1) * r * 0.4, Math.sin(a1) * r * 0.2);
                Draw.triangle(b, c, p0, p1, color.argb(), 0x00FFFFFF);
            }
        }
        Draw.end(b, true, true);
    }
}
