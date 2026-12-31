package pl.ascent.client.module;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import pl.ascent.client.setting.*;

/** Klawisz: szybko przelacza slot z energia (mace swap) do hotbaru. */
public class MaceSwap extends Module {
    public MaceSwap() { super("MaceSwap", Category.COMBAT); }
    @Override public void onEnable() {
        if (mc.player == null) { enabled = false; return; }
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.MACE)) { mc.player.getInventory().selectedSlot = i; enabled = false; return; }
        }
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.MACE)) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, mc.player.getInventory().selectedSlot, net.minecraft.screen.slot.SlotActionType.SWAP, mc.player);
                break;
            }
        }
        enabled = false;
    }
}
