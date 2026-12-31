package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Po wlaczeniu nie zmienia odrzutu (antyknockback nie dziala czysto). Ustawienia: pokazuje przekroczony odrzut. */
public class Velocity extends Module {
    private final NumberSetting horizontal = add(new NumberSetting("Poziomo (%)", 100, 0, 100, 5));
    private final NumberSetting vertical = add(new NumberSetting("Pionowo (%)", 100, 0, 100, 5));
    public Velocity() { super("Velocity", Category.COMBAT); }
}
