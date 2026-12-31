package pl.ascent.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;


/** Atakuje cel, ktory jest pod celownikiem. */
public class TriggerBot extends Module {
    private final NumberSetting minDelay = add(new NumberSetting("Min opóźnienie (ms)", 100, 0, 500, 10));
    private final NumberSetting maxDelay = add(new NumberSetting("Max opóźnienie (ms)", 250, 0, 500, 10));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 3, 1, 5, 0.1));
    private final NumberSetting chance = add(new NumberSetting("Szansa (%)", 100, 10, 100, 5));
    private final BoolSetting players = add(new BoolSetting("Gracze", true));
    private final BoolSetting mobs = add(new BoolSetting("Moby", true));
    private final BoolSetting invisible = add(new BoolSetting("Niewidzialni", false));
    private final BoolSetting showTarget = add(new BoolSetting("Pokaż cel", true));
    private final ColorSetting boxColor = add(new ColorSetting("Kolor ramki celu", 0xFFEF4444));

    private long nextAttack;
    private int pausedTicks;

    public TriggerBot() { super("TriggerBot", Category.COMBAT); }

    @Override public void onDisable() { nextAttack = 0; pausedTicks = 0; }

    @Override public void onTick() {
        if (pausedTicks > 0) { pausedTicks--; nextAttack = 0; return; }
        // Klikanie w GUI, menu albo konsoli moglo by kliknac w zly slot.
        if (mc.currentScreen != null || mc.interactionManager == null
                || mc.player.getAttackCooldownProgress(0f) < 0.95f) return;
        Entity target = target();
        if (target == null) { nextAttack = 0; return; }
        long now = System.currentTimeMillis();
        if (nextAttack == 0) {
            double lo = Math.min(minDelay.value, maxDelay.value), hi = Math.max(minDelay.value, maxDelay.value);
            nextAttack = now + (long) (lo + Math.random() * (hi - lo));
        }
        if (now < nextAttack || Math.random() * 100 > chance.value) return;
        boolean crit = mc.player.fallDistance > 0 && !mc.player.isOnGround();
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND); // klientowo, tylko animacja
        if (crit) mc.player.addCritParticles(target);
        nextAttack = 0;
        pausedTicks = 5;
    }

    private Entity target() {
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return null;
        Entity e = hit.getEntity();
        return isValid(e) ? e : null;
    }

    private boolean isValid(Entity e) {
        if (e == null || e == mc.player || !e.isAlive()) return false;
        if (mc.player.distanceTo(e) > range.value) return false;
        if (e.isInvisible() && !invisible.value) return false;
        if (e instanceof PlayerEntity) return players.value;
        return mobs.value && e instanceof LivingEntity;
    }

    @Override public void onWorldRender(Frame frame) {
        if (!showTarget.value) return;
        Entity t = target();
        if (t == null) return;
        Draw.boundingBox(t.getLerpedPos(frame.delta()).subtract(frame.cam()).add(-t.getWidth() / 2.0, -t.getHeight() / 2.0, -t.getWidth() / 2.0),
                t.getWidth(), t.getHeight(), boxColor.argb(), 2f);
    }
}
