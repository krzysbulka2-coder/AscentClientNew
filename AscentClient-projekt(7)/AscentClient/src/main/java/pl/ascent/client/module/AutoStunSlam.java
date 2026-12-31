package pl.ascent.client.module;

import pl.ascent.client.setting.*;
/** Po zlamaniu tarczy uderza macem (blast slam). Prosty placeholder z ustawieniami. */
public class AutoStunSlam extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 120, 20, 400, 10));
    public AutoStunSlam() { super("AutoStunSlam", Category.COMBAT); }
}
