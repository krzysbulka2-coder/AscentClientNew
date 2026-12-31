package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Lupa na klawiszu modulu (w GUI przypisz bind). */
public class Zoom extends Module {
    private final NumberSetting fov = add(new NumberSetting("FOV", 30, 10, 60, 5));

    private double savedFov = -1;

    public Zoom() { super("Zoom", Category.VISUALS); }

    @Override public void onDisable() { restore(); }

    private void restore() {
        if (savedFov >= 0 && mc.options != null) {
            mc.options.getFov().setValue(savedFov);
            savedFov = -1;
        }
    }

    @Override public void onTick() {
        if (mc.options == null) return;
        if (savedFov < 0) savedFov = mc.options.getFov().getValue();
        mc.options.getFov().setValue(fov.value);
    }
}
