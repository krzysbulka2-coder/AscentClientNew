package pl.ascent.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import pl.ascent.client.setting.*;

/** Zaklada totem z ekwipunku do off-handu, zanim gracz zginie. */
public class AutoTotem extends Module {
    private final ModeSetting mode = add(new ModeSetting("Tryb", "Auto", "Tylko gdy brak", "Tylko gdy HP niskie"));
    private final NumberSetting hp = add(new NumberSetting("Próg HP", 10, 1, 20, 1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 250, 50, 1000, 50));
    private final BoolSetting hud = add(new BoolSetting("Licznik totemów", true));

    private long lastSwap;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override public void onDisable() { lastSwap = 0; }

    private static boolean isTotem(ItemStack s) { return s.isOf(Items.TOTEM_OF_UNDYING); }

    private int count() {
        return mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
    }

    @Override public void onTick() {
        if (mc.currentScreen != null) return; // nie mieszamy w ekwipunku, gdy gracz go oglada
        if (isTotem(mc.player.getOffHandStack())) return;
        double health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        boolean want = switch (mode.index) {
            case 1 -> count() > 0;
            case 2 -> health <= hp.value && count() > 0;
            default -> count() > 0;
        };
        if (!want) return;
        long now = System.currentTimeMillis();
        if (now - lastSwap < delay.value) return;
        PlayerInventory inv = mc.player.getInventory();
        int slot = inv.getSlotWithStack(new ItemStack(Items.TOTEM_OF_UNDYING));
        if (slot < 0) return;
        // W hotbarze slot to ten sam numer; w reszcie ekwipunku trzeba doliczyc ochrone.
        int networkSlot = slot < 9 ? slot : slot + 36;
        lastSwap = now;
        mc.interactionManager.clickSlot(0, networkSlot, 40, SlotActionType.SWAP, mc.player);
    }

    @Override public void onHudRender(DrawContext ctx, float delta) {
        if (!hud.value || mc.player.isSpectator()) return;
        int n = count();
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int x = w / 2 - 9 - 8 - 22, y = h - 22;
        ctx.fill(x, y, x + 20, y + 20, 0xA0101014);
        ctx.fill(x, y + 19, x + 20, y + 20, isTotem(mc.player.getOffHandStack()) ? 0xFF22C55E : 0xFF8B5CF6);
        ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), x + 2, y + 2);
        String text = String.valueOf(n);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x + 11f, y + 9f, 0);
        ctx.getMatrices().scale(0.75f, 0.75f, 1f);
        ctx.drawText(mc.textRenderer, text, 2 - mc.textRenderer.getWidth(text) / 2, -8, 0xFFFFFFFF, true);
        ctx.getMatrices().pop();
    }
}
