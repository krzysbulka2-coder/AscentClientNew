package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Po uderzeniu w cel lekko puszcza W, zeby zwiekszyc jego odrzut (W-tap). */
public class WTap extends Module {
    private final NumberSetting delay = add(new NumberSetting("Czas puszczenia (ms)", 90, 30, 250, 10));
    private long releaseUntil;

    public WTap() { super("WTap", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        if (releaseUntil > 0 && now > releaseUntil) { mc.options.forwardKey.setPressed(true); releaseUntil = 0; }
        if (mc.player.getAttackCooldownProgress(0f) < 0.9f && mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult
                && mc.options.forwardKey.isPressed()) {
            mc.options.forwardKey.setPressed(false);
            releaseUntil = now + (long) delay.value;
        }
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.forwardKey.setPressed(false); releaseUntil = 0; }
}
