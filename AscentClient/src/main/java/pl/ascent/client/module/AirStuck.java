package pl.ascent.client.module;

import net.minecraft.util.math.Vec3d;
import pl.ascent.client.setting.*;

/** Zatrzymuje gracza w miejscu (lub lewituje, gdy wlaczone). Klawisz modulu = przytrzymanie. */
public class AirStuck extends Module {
    private final BoolSetting hover = add(new BoolSetting("Lewituj", false));
    private final NumberSetting pull = add(new NumberSetting("Siła przyciągania", 0.6, 0.1, 1, 0.05));
    private Vec3d anchor;

    public AirStuck() { super("AirStuck", Category.MOVEMENT); }

    @Override public void onEnable() { anchor = null; }
    @Override public void onDisable() { anchor = null; }

    @Override public void onTick() {
        if (mc.player == null) return;
        if (anchor == null) anchor = mc.player.getPos();
        Vec3d pos = mc.player.getPos();
        Vec3d v = mc.player.getVelocity();
        if (hover.value) {
            mc.player.setVelocity(v.x * (1 - pull.f()), 0, v.z * (1 - pull.f()));
        } else {
            double dx = anchor.x - pos.x, dz = anchor.z - pos.z;
            mc.player.setVelocity(v.x + dx * pull.value, Math.max(v.y, 0) * 0.2, v.z + dz * pull.value);
        }
    }
}
