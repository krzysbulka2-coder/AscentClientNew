package pl.ascent.client.module;

import net.minecraft.util.Hand;
import pl.ascent.client.setting.*;

/** Klika za gracza, gdy trzymasz LPM (losowe odstepy i mala szansa). */
public class AutoClicker extends Module {
    private final NumberSetting cps = add(new NumberSetting("Kliknięcia/s", 10, 1, 20, 1));
    private final NumberSetting chance = add(new NumberSetting("Szansa (%)", 100, 10, 100, 5));
    private final BoolSetting onlyWhenHolding = add(new BoolSetting("Tylko przy LPM", true));
    private long next;

    public AutoClicker() { super("AutoClicker", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen != null) return;
        if (onlyWhenHolding.value && !mc.options.attackKey.isPressed()) return;
        long now = System.currentTimeMillis();
        if (now < next) return;
        next = now + (long) (1000.0 / Math.max(1, cps.value) + Math.random() * 40 - 20);
        if (Math.random() * 100 > chance.value) return;
        if (mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit
                && hit.getEntity() instanceof net.minecraft.entity.Entity e && e.isAlive()) {
            mc.interactionManager.attackEntity(mc.player, e);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
