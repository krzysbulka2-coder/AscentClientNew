package pl.ascent.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import pl.ascent.client.setting.*;

/** Auto wędka: gdy haczyk jest blisko innego gracza, szarpie wędką. */
public class AutoFishing extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg haczyka", 1.2, 0.3, 3, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 300, 100, 1000, 50));
    private long last;

    public AutoFishing() { super("AutoFishing", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.world == null) return;
        Entity hook = null;
        for (Entity e : mc.world.getEntities()) {
            if (e instanceof net.minecraft.entity.projectile.FishingBobberEntity bobber && bobber.getOwner() == mc.player) { hook = e; break; }
        }
        if (hook == null) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.value) return;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            if (p.getPos().distanceTo(hook.getPos()) <= range.value) {
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                last = now;
                return;
            }
        }
    }
}
