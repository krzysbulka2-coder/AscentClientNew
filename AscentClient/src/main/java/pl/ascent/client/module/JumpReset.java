package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Po trafieniu w ciebie automatycznie podskakuje, zeby zmniejszyc odrzut (tzw. jump reset). */
public class JumpReset extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 60, 0, 300, 10));
    private long lastHurt;
    private float lastHealth = -1;
    private long pressUntil;

    public JumpReset() { super("JumpReset", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null) return;
        float hp = mc.player.getHealth();
        if (lastHealth >= 0 && hp < lastHealth - 0.1f) lastHurt = System.currentTimeMillis();
        lastHealth = hp;
        if (lastHurt == 0) return;
        long now = System.currentTimeMillis();
        if (now - lastHurt >= delay.value && now - lastHurt < delay.value + 120) {
            mc.options.jumpKey.setPressed(true);
            pressUntil = now + 30;
            lastHurt = 0;
        }
        if (pressUntil != 0 && now > pressUntil) { mc.options.jumpKey.setPressed(false); pressUntil = 0; }
    }
    @Override public void onDisable() {
        if (mc.options != null) mc.options.jumpKey.setPressed(false);
        pressUntil = 0; lastHurt = 0; lastHealth = -1;
    }
}
