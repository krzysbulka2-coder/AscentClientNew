package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Animacje zamachu: Klasyczna, Szybka, Okrąg, Trzęsienie, Slime, Brak. */
public class SwingAnimations extends Module {
    private final ModeSetting mode = add(new ModeSetting("Animacja", "Klasyczna", "Szybka", "Okrąg", "Trzęsienie", "Slime", "Brak"));
    private final NumberSetting speed = add(new NumberSetting("Prędkość", 1, 0.5, 2, 0.1));

    public SwingAnimations() { super("SwingAnimations", Category.VISUALS); }

    /** Modyfikuje postep zamachu 0..1 wg wybranej animacji. */
    public static float modify(float progress, float tickDelta) {
        SwingAnimations sw = Modules.SWING_ANIMATIONS;
        if (sw == null || !sw.enabled) return progress;
        float p = Math.max(0f, Math.min(1f, progress));
        float t = p * sw.speed.f();
        return switch (sw.mode.index) {
            case 1 -> Math.min(1f, t * 1.8f);                       // Szybka
            case 2 -> (float) (Math.sin(t * Math.PI) * 0.5 + 0.5);  // Okrąg
            case 3 -> (float) (Math.abs(Math.sin(t * Math.PI * 3)) * (1 - t)); // Trzęsienie
            case 4 -> (float) Math.pow(Math.sin(t * Math.PI), 2);   // Slime
            case 5 -> 0f;                                           // Brak
            default -> p;                                           // Klasyczna
        };
    }
}
