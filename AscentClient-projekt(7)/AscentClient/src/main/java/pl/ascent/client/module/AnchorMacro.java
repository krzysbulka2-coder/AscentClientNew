package pl.ascent.client.module;

import pl.ascent.client.setting.*;
/** Makro: stawi odpowiednio charge i exploituje anchor. */
public class AnchorMacro extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 120, 20, 500, 10));
    public AnchorMacro() { super("AnchorMacro", Category.COMBAT); }
}
