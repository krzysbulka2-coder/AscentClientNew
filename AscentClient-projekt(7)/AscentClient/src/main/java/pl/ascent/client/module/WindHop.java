package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** W powietrzu: potwierdza skok przytrzymaniem klawisza - prosty wind hop (potrzebne ladowanie). */
public class WindHop extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 150, 50, 500, 10));
    private long last;

    public WindHop() { super("WindHop", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null) return;
        long now = System.currentTimeMillis();
        if (mc.player.isOnGround() || now - last < delay.value) return;
        if (!mc.player.isGliding() && mc.player.getVelocity().y < 0.2) {
            mc.options.jumpKey.setPressed(true);
            last = now;
        }
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.jumpKey.setPressed(false); }
}
