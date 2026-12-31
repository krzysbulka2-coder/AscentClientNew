package pl.ascent.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

import java.util.Comparator;

/** Atakuje wszystkie cele w zasiegu, patrzac na nie automatycznie. */
public class KillAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg", 3.5, 2, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 120, 0, 500, 10));
    private final NumberSetting chance = add(new NumberSetting("Szansa (%)", 100, 10, 100, 5));
    private final ModeSetting mode = add(new ModeSetting("Tryb", "Jeden cel", "Wielu"));
    private final BoolSetting players = add(new BoolSetting("Gracze", true));
    private final BoolSetting mobs = add(new BoolSetting("Moby", true));
    private final BoolSetting invisible = add(new BoolSetting("Niewidzialni", false));
    private final BoolSetting rotate = add(new BoolSetting("Patrz na cel", true));
    private final BoolSetting swing = add(new BoolSetting("Animacja ręki", true));
    private final BoolSetting showTargets = add(new BoolSetting("Pokaż cele", true));
    private final ColorSetting boxColor = add(new ColorSetting("Kolor ramki celu", 0xFFEF4444));

    private long lastAttack;

    public KillAura() { super("KillAura", Category.COMBAT); }

    @Override public void onDisable() { lastAttack = 0; }

    private boolean valid(Entity e) {
        if (e == null || e == mc.player || !e.isAlive()) return false;
        if (mc.player.distanceTo(e) > range.value) return false;
        if (e.isInvisible() && !invisible.value) return false;
        if (e instanceof PlayerEntity) return players.value;
        return mobs.value && e instanceof LivingEntity;
    }

    private LivingEntity findTarget() {
        Box box = mc.player.getBoundingBox().expand(range.value);
        java.util.List<LivingEntity> list = mc.world.getEntitiesByClass(LivingEntity.class, box, this::valid);
        if (list.isEmpty()) return null;
        if (mode.get().equals("Wielu")) return list.get((int) (Math.random() * list.size()));
        return list.stream().min(Comparator.comparingDouble(mc.player::distanceTo)).orElse(null);
    }

    private static float[] anglesTo(Vec3d from, Vec3d to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double flat = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx))) - 90f;
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, flat)));
        return new float[]{yaw, pitch};
    }

    @Override public void onTick() {
        if (mc.interactionManager == null) return;
        if (mc.player.getAttackCooldownProgress(0f) < 0.95f) return;
        long now = System.currentTimeMillis();
        if (now - lastAttack < delay.value) return;
        LivingEntity target = findTarget();
        if (target == null) { TargetEsp.setTarget(null); return; }
        if (Math.random() * 100 > chance.value) return;
        if (rotate.value) {
            float[] a = anglesTo(mc.player.getEyePos(), target.getBoundingBox().getCenter());
            mc.player.setYaw(a[0]);
            mc.player.setPitch(a[1]);
        }
        mc.interactionManager.attackEntity(mc.player, target);
        TargetEsp.setTarget(target);
        if (swing.value) mc.player.swingHand(Hand.MAIN_HAND);
        lastAttack = now;
    }

    @Override public void onWorldRender(Frame frame) {
        if (!showTargets.value) return;
        Vec3d cam = frame.cam();
        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class,
                mc.player.getBoundingBox().expand(range.value), this::valid)) {
            Vec3d pos = e.getLerpedPos(frame.delta()).subtract(cam);
            double hw = e.getWidth() / 2.0;
            Draw.boundingBox(pos.add(-hw, 0, -hw), e.getWidth(), e.getHeight(), boxColor.argb(), 1.5f);
        }
    }
}
