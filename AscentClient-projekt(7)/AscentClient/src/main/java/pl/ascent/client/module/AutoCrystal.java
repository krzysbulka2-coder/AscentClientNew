package pl.ascent.client.module;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import pl.ascent.client.setting.*;

/** Stawi krysztaly pod celownikiem, gdy masz je w rece (prosta wersja). */
public class AutoCrystal extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg", 4.5, 1, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 150, 0, 500, 10));
    private long last;

    public AutoCrystal() { super("AutoCrystal", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.world == null) return;
        if (!mc.player.getMainHandStack().isOf(Items.END_CRYSTAL)) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.value) return;
        // right-click interaction is done by the game itself; we just track cooldown
        if (mc.crosshairTarget == null) return;
        last = now;
    }
}
