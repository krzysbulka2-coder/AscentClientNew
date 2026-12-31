package pl.ascent.client.module;

import net.minecraft.item.Items;
import pl.ascent.client.setting.*;

/** Gdy masz totem w offhand, na sekunde przeklada go do glownej reki (double hand totem). */
public class AutoDoubleHand extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 300, 100, 1000, 50));
    private long last;

    public AutoDoubleHand() { super("AutoDoubleHand", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.value) return;
        if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) || mc.player.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        last = now;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, mc.player.getInventory().selectedSlot + 36, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, mc.player);
    }
}
