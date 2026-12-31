package pl.ascent.client.module;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import pl.ascent.client.setting.*;

/** Zaklada najlepsza zbroje z ekwipunku w puste sloty. Sloty: 5-8 zbroja, 9-35 plecak, 36-44 hotbar. */
public class AutoArmor extends Module {
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 200, 50, 1000, 50));
    private long last;

    public AutoArmor() { super("AutoArmor", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null || mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen) return;
        if (mc.player.age % 5 != 0) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.value) return;
        int target = findArmorSlot();
        if (target < 0) return;
        EquipmentSlot slot = slotFor(target);
        if (slot == null || !mc.player.getEquippedStack(slot).isEmpty()) return;
        int source = bestArmorFor(slot);
        if (source < 0) return;
        int netFrom = source < 9 ? 36 + source : source;   // PlayerInventory 0-8 hotbar -> 36-44, 9-35 -> 9-35
        int netTo = switch (slot) { case HEAD -> 5; case CHEST -> 6; case LEGS -> 7; case FEET -> 8; default -> -1; };
        if (netTo < 0) return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, netFrom, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, netTo, 0, SlotActionType.PICKUP, mc.player);
        last = now;
    }

    private EquipmentSlot slotFor(int networkSlot) {
        return switch (networkSlot) {
            case 5 -> EquipmentSlot.HEAD; case 6 -> EquipmentSlot.CHEST;
            case 7 -> EquipmentSlot.LEGS; case 8 -> EquipmentSlot.FEET;
            default -> null;
        };
    }
    private int findArmorSlot() {
        for (int i = 5; i <= 8; i++) if (mc.player.playerScreenHandler.getSlot(i).getStack().isEmpty()) return i;
        return -1;
    }
    private int bestArmorFor(EquipmentSlot slot) {
        int best = -1, bestScore = -1;
        for (int i = 0; i < 36; i++) {
            ItemStack st = mc.player.getInventory().getStack(i);
            if (st.isEmpty()) continue;
            EquippableComponent eq = st.get(DataComponentTypes.EQUIPPABLE);
            if (eq == null || eq.slot() != slot) continue;
            int score = st.getMaxDamage() - st.getDamage();
            if (score > bestScore) { bestScore = score; best = i; }
        }
        return best;
    }
}
