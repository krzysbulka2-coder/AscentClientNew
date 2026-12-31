package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

public class Tracers extends Module {
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xFF8B5CF6));
    private final NumberSetting width = add(new NumberSetting("Grubość", 2, 1, 6, 0.5));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 256, 16, 512, 16));
    private final ModeSetting target = add(new ModeSetting("Cel linii", "Nogi", "Środek", "Głowa"));
    private final BoolSetting invisible = add(new BoolSetting("Niewidzialni", false));

    public Tracers() { super("Tracers", Category.VISUALS); }

    @Override public void onWorldRender(Frame frame) {
        Vec3d look = Vec3d.fromPolar(frame.camera().getPitch(), frame.camera().getYaw());
        BufferBuilder b = Draw.beginLines();
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || p.isInvisible() && !invisible.value) continue;
            if (mc.player.distanceTo(p) > range.value) continue;
            Vec3d end = p.getLerpedPos(frame.delta())
                    .add(0, p.getHeight() * target.index * 0.5, 0).subtract(frame.cam());
            // Gracz za plecami: ucinamy linie tuz przed kamera, inaczej shader ja wykrzywi.
            double depth = end.dotProduct(look);
            if (depth < 0.1) end = look.lerp(end, 0.9 / (1 - depth));
            Draw.line(b, look, end, color.argb(), color.argb());
        }
        Draw.endLines(b, width.f(), true);
    }
}
