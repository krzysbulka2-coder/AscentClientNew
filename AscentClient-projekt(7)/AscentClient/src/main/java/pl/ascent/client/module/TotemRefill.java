package pl.ascent.client.module;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import pl.ascent.client.setting.*;

/** Uzupelnia hotbar totemami, gdy zostalo malo. */
public class TotemRefill extends Module {
    private final NumberSetting min = add(new NumberSetting("Miniczba w hotbarze", 1, 0, 9, 1));

    public TotemRefill() { super("TotemRefill", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.player.age % 10 != 0) return;
        int inHotbar = 0, empty = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isOf(Items.TOTEM_OF_UNDYING)) inHotbar++;
            else if (st.isEmpty() && empty < 0) empty = i;
        }
        if (inHotbar >= min.value || empty < 0) return;
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                return;
            }
        }
    }
}
