package pl.ascent.client.module;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import pl.ascent.client.setting.*;

/** Gdy tarcza przeciwnika jest podniesiona, klika LPM w niego (bicie w tarcze). */
public class ShieldBreaker extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg", 3, 1, 5, 0.5));

    public ShieldBreaker() { super("ShieldBreaker", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!(mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof PlayerEntity p) || !p.isBlocking()) return;
        if (mc.player.distanceTo(p) > range.value) return;
        if (mc.player.getAttackCooldownProgress(0f) < 0.95f) return;
        mc.interactionManager.attackEntity(mc.player, p);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
