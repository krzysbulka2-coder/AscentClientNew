package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Nie pozwala niechcaco uderzyc w swojego; blokuje klikniecie, gdy pod celownikiem sa odrzucone cele. */
public class AntiMisclick extends Module {
    private final BoolSetting onlyPlayers = add(new BoolSetting("Tylko gracze", true));
    public AntiMisclick() { super("AntiMisclick", Category.COMBAT); }
}
