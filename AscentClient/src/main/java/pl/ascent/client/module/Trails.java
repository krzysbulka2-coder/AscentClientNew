package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Trails extends Module {
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xB08B5CF6));
    private final NumberSetting time = add(new NumberSetting("Czas (s)", 1, 0.2, 5, 0.1));
    private final NumberSetting height = add(new NumberSetting("Wysokość", 1.8, 0.1, 2, 0.1));
    private final BoolSetting glow = add(new BoolSetting("Świecenie", true));
    private final BoolSetting others = add(new BoolSetting("Inni gracze", false));

    private record Point(Vec3d pos, long born) {}
    private final Map<UUID, Deque<Point>> trails = new HashMap<>();

    public Trails() { super("Trails", Category.VISUALS); }

    @Override public void onDisable() { trails.clear(); }

    @Override public void onWorldRender(Frame frame) {
        long now = System.currentTimeMillis();
        double life = time.value * 1000;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p != mc.player && (!others.value || p.isInvisible())) continue;
            Deque<Point> trail = trails.computeIfAbsent(p.getUuid(), id -> new ArrayDeque<>());
            Vec3d pos = p.getLerpedPos(frame.delta());
            Point last = trail.peekLast();
            if (last != null && last.pos.distanceTo(pos) > 8) { trail.clear(); last = null; } // teleport
            if (last == null || last.pos.distanceTo(pos) > 0.05) trail.addLast(new Point(pos, now));
        }
        trails.values().forEach(t -> t.removeIf(point -> now - point.born > life));
        trails.values().removeIf(Deque::isEmpty);

        BufferBuilder b = Draw.begin(VertexFormat.DrawMode.QUADS);
        for (Deque<Point> trail : trails.values()) {
            Point prev = null;
            for (Point point : trail) {
                if (prev != null) {
                    int c1 = colorAt(prev, now, life), c2 = colorAt(point, now, life);
                    Vec3d a = prev.pos.subtract(frame.cam()), z = point.pos.subtract(frame.cam());
                    Draw.vertex(b, a, c1);
                    Draw.vertex(b, z, c2);
                    Draw.vertex(b, z.add(0, height.value, 0), c2);
                    Draw.vertex(b, a.add(0, height.value, 0), c1);
                }
                prev = point;
            }
        }
        Draw.end(b, false, glow.value);
    }

    private int colorAt(Point p, long now, double life) {
        float age = (float) ((now - p.born) / life);
        return ColorSetting.fade(color.argb(age * 0.5f), 1f - age);
    }
}
