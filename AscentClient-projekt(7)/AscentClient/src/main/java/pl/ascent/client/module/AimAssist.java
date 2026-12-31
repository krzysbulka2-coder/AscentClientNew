package pl.ascent.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.setting.*;

/** Delikatne przysysanie celownika do najblizszego celu, gdy patrzysz w jego strone. */
public class AimAssist extends Module {
    private final NumberSetting strength = add(new NumberSetting("Siła", 0.08, 0.01, 0.5, 0.01));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 6, 1, 12, 0.5));
    private final NumberSetting cone = add(new NumberSetting("Pole widzenia (°)", 25, 5, 90, 5));
    private final BoolSetting players = add(new BoolSetting("Gracze", true));
    private final BoolSetting mobs = add(new BoolSetting("Moby", true));
    private final BoolSetting vertical = add(new BoolSetting("Pionowo", false));

    public AimAssist() { super("AimAssist", Category.COMBAT); }

    /** Obrót gracza w strone punktu o ulamek roznicy katow. */
    public static void pull(MinecraftClient mc, Vec3d point, float k) {
        if (mc.player == null) return;
        Vec3d eye = mc.player.getEyePos();
        double dx = point.x - eye.x, dy = point.y - eye.y, dz = point.z - eye.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90f;
        float targetPitch = (float) (-Math.toDegrees(Math.atan2(dy, flat)));
        float dyaw = wrap(targetYaw - mc.player.getYaw());
        mc.player.setYaw(mc.player.getYaw() + dyaw * k);
        if (k >= 0) mc.player.setPitch(mc.player.getPitch() + (targetPitch - mc.player.getPitch()) * (k < 1 ? k : 1));
    }
    private static float wrap(float a) {
        while (a > 180f) a -= 360f;
        while (a < -180f) a += 360f;
        return a;
    }

    @Override public void onTick() {
        if (mc.player == null || mc.world == null) return;
        Box box = mc.player.getBoundingBox().expand(range.value);
        LivingEntity best = null;
        double bestAngle = cone.value;
        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class, box, x -> x != mc.player && x.isAlive()
                && (x instanceof net.minecraft.entity.player.PlayerEntity ? players.value : mobs.value))) {
            Vec3d to = e.getBoundingBox().getCenter().subtract(mc.player.getEyePos());
            double ang = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dotProduct(mc.player.getRotationVec(1f))))));
            if (ang < bestAngle) { bestAngle = ang; best = e; }
        }
        if (best != null) {
            Vec3d point = best.getBoundingBox().getCenter();
            if (!vertical.value) point = new Vec3d(point.x, mc.player.getEyePos().y, point.z);
            pull(mc, point, strength.f());
        }
    }
}
