package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Zwraca zasieg interakcji z encjami (teoretyczny) - tu tylko pokazowa wartosc; gra nie pozwala go zmienic z klienta. */
public class Reach extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg", 4.5, 3, 6.5, 0.1));
    public Reach() { super("Reach", Category.COMBAT); }
}
