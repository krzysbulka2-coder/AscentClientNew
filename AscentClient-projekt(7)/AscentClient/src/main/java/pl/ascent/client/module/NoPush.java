package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Brak odrzutu od encji i plynow (puchanie) - mozna przechodzic przez tlum. */
public class NoPush extends Module {
    private final BoolSetting entities = add(new BoolSetting("Encje", true));
    private final BoolSetting fluids = add(new BoolSetting("Woda", false));
    public static boolean active;

    public NoPush() { super("NoPush", Category.MOVEMENT); }

    @Override public void onEnable() { active = true; }
    @Override public void onDisable() { active = false; }
    @Override public void onTick() { active = enabled; }

    public boolean water() { return fluids.value; }
    public boolean entities() { return entities.value; }
}
