package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Zmienia kolor nieba. Mixin dostaje kolor z SkyColor.*, tutaj tylko ustawienia. */
public class Ambience extends Module {
    private final ModeSetting theme = add(new ModeSetting("Niebo", "Fioletowe", "Niebieskie", "Zachód słońca", "Zielone", "Ciemne", "Tęcza", "Własne"));
    private final ColorSetting custom = add(new ColorSetting("Kolor własny", 0xFF7C3AED));

    public Ambience() { super("Ambience", Category.VISUALS); }

    /** 0xRRGGBB koloru nieba w danej chwili. */
    public static int skyColor() {
        Ambience a = Modules.AMBIENCE;
        if (a == null || !a.enabled) return -1;
        int rgb = switch (a.theme.index) {
            case 0 -> 0x7C3AED; case 1 -> 0x1D4ED8; case 2 -> 0xF97316;
            case 3 -> 0x16A34A; case 4 -> 0x0B1020;
            case 5 -> java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 6000L) / 6000f, 0.8f, 0.95f);
            default -> a.custom.argb() & 0xFFFFFF;
        };
        return rgb;
    }
}
