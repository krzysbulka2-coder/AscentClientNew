package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Dwa szybkie skoki po upadku (double tap) - przytrzymuje spacje w oknie upadku. */
public class DoubleTap extends Module {
    private final NumberSetting window = add(new NumberSetting("Okno (ms)", 120, 40, 300, 10));
    private long lastGround;
    public DoubleTap() { super("DoubleTap", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        if (mc.player.isOnGround() && mc.player.fallDistance > 1) lastGround = now;
        if (lastGround > 0 && now - lastGround < window.value) mc.options.jumpKey.setPressed(true);
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.jumpKey.setPressed(false); lastGround = 0; }
}
