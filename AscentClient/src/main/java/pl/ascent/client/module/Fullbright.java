package pl.ascent.client.module;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import pl.ascent.client.setting.*;

/** Jasność jak night vision, ale bez brudu na ekranie i bez ikony efektu. */
public class Fullbright extends Module {
    private final NumberSetting gamma = add(new NumberSetting("Gamma", 10, 1, 16, 0.5));
    private final ModeSetting mode = add(new ModeSetting("Tryb", "Gamma", "Night Vision"));

    public Fullbright() { super("Fullbright", Category.VISUALS); }

    @Override public void onTick() {
        if (mc.options == null) return;
        if (mode.index == 0) {
            mc.options.getGamma().setValue(gamma.value);
        } else if (mc.player != null && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            // Efekt tylko po stronie klienta: serwer o nim nie wie.
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION,
                    StatusEffectInstance.INFINITE, 0, false, false, false));
        }
    }
}
