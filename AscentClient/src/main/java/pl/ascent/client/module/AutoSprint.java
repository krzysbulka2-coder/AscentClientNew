package pl.ascent.client.module;

import pl.ascent.client.setting.*;

/** Trzymanie biegu bez dwukliku W. */
public class AutoSprint extends Module {
    private final BoolSetting onlyForward = add(new BoolSetting("Tylko do przodu", true));

    public AutoSprint() { super("AutoSprint", Category.MOVEMENT); }

    @Override public void onTick() {
        if (onlyForward.value && mc.player.input.getMovementInput().y <= 0) return;
        if (!mc.player.isSneaking() && mc.player.getHungerManager().getFoodLevel() > 6) {
            mc.player.setSprinting(true);
        }
    }
}
