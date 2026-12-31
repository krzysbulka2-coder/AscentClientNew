package pl.ascent.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import pl.ascent.client.setting.*;

/** Przytrzymaj LPM: lekko dopasowuje celownik do celu, na ktory patrzysz (tylko widoczny, bez obracania za sciane). */
public class ClickAimAssist extends Module {
    private final NumberSetting strength = add(new NumberSetting("Siła", 0.15, 0.01, 1, 0.01));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 5, 1, 10, 0.5));
    private final BoolSetting onlyWhenClicking = add(new BoolSetting("Tylko przy klikaniu", true));

    public ClickAimAssist() { super("ClickAimAssist", Category.COMBAT); }

    @Override public void onTick() {
        if (onlyWhenClicking.value && !mc.options.attackKey.isPressed()) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        Entity e = hit.getEntity();
        if (!(e instanceof LivingEntity) || e == mc.player || !e.isAlive()) return;
        if (mc.player.distanceTo(e) > range.value) return;
        AimAssist.pull(mc, e.getBoundingBox().getCenter(), strength.f());
    }
}
