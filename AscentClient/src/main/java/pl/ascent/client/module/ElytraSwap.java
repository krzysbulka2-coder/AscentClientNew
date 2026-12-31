package pl.ascent.client.module;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import pl.ascent.client.setting.*;

/** Klawisz: zamienia zbroje klatkowa z elytra (lub zaloz elytre z ekwipunku). Slot 6 = klatka. */
public class ElytraSwap extends Module {
    public ElytraSwap() { super("ElytraSwap", Category.COMBAT); }
    @Override public void onEnable() {
        if (mc.player == null || mc.interactionManager == null) { enabled = false; return; }
        net.minecraft.item.ItemStack chest = mc.player.playerScreenHandler.getSlot(6).getStack();
        boolean chestIsElytra = chest.isOf(Items.ELYTRA);
        int from = -1;
        for (int i = 0; i < 36; i++) {
            net.minecraft.item.ItemStack st = mc.player.getInventory().getStack(i);
            if (chestIsElytra ? (!st.isEmpty() && st.get(net.minecraft.component.DataComponentTypes.EQUIPPABLE) != null
                    && st.get(net.minecraft.component.DataComponentTypes.EQUIPPABLE).slot() == net.minecraft.entity.EquipmentSlot.CHEST && !st.isOf(Items.ELYTRA))
                    : st.isOf(Items.ELYTRA)) { from = i; break; }
        }
        if (from < 0) { enabled = false; return; }
        int net = from < 9 ? 36 + from : from;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, net, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 6, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, net, 0, SlotActionType.PICKUP, mc.player);
        enabled = false;
    }
}
