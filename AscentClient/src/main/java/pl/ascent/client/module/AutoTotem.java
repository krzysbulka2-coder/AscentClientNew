package pl.ascent.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import pl.ascent.client.setting.*;

/**
 * Zaklada totem z ekwipunku do off-handu. Dwa warianty:
 * - openInventory = true  ("LEGIT Auto Totem"): otwiera ekwipunek, klika totem i zamyka ekran,
 * - openInventory = false ("Auto Totem"):    robi to samo w tle, bez otwierania ekwipunku.
 */
public class AutoTotem extends Module {
    private final boolean openInventory;
    private final ModeSetting mode = add(new ModeSetting("Tryb", "Auto", "Tylko gdy brak", "Tylko gdy HP niskie"));
    private final NumberSetting hp = add(new NumberSetting("Próg HP", 10, 1, 20, 1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 250, 50, 1000, 50));
    private final BoolSetting hud = add(new BoolSetting("Licznik totemów", true));

    private long lastSwap;
    private boolean openedByUs;

    public AutoTotem(String name) { this(name, false); }
    public AutoTotem(String name, boolean openInventory) {
        super(name, Category.COMBAT);
        this.openInventory = openInventory;
    }

    @Override public void onDisable() {
        lastSwap = 0;
        if (openedByUs && mc.player != null) { mc.player.closeHandledScreen(); openedByUs = false; }
    }

    private static boolean isTotem(ItemStack s) { return s.isOf(Items.TOTEM_OF_UNDYING); }

    private int count() {
        return mc.player.getInventory().count(Items.TOTEM_OF_UNDYING);
    }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (isTotem(mc.player.getOffHandStack())) { closeIfOurs(); return; }
        // Wariant "Auto Totem" dziala tylko, gdy gracz nie patrzy w ekwipunek;
        // wariant "LEGIT" sam otwiera ekwipunek i go zamyka.
        if (!openInventory && mc.currentScreen != null) return;
        int slot = findTotem();
        if (slot < 0) { closeIfOurs(); return; }
        double health = mc.player.getHealth() + mc.player.getAbsorptionAmount();
        boolean want = switch (mode.index) {
            case 2 -> health <= hp.value;
            default -> true; // "Auto" i "Tylko gdy brak": zawsze, gdy off-hand pusty
        };
        if (!want) { closeIfOurs(); return; }
        long now = System.currentTimeMillis();
        if (now - lastSwap < delay.value) return;
        lastSwap = now;

        if (openInventory && mc.currentScreen != null && !openedByUs) return; // gracz sam ma otwarty ekwipunek
        if (openInventory && mc.currentScreen == null) {
            mc.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(mc.player));
            openedByUs = true;
            return; // klikniemy w nastepnym ticku, gdy ekwipunek sie otworzy
        }
        if (openInventory && !(mc.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen)) return;

        // Sloty sieciowe PlayerScreenHandler: 9..35 main, 36..44 hotbar, 45 offhand.
        // Slot z PlayerInventory 0..35 to hotbar+main (0..8 hotbar, 9..35 main).
        int networkSlot = slot < 9 ? 36 + slot : slot + 0; // 0..8 -> 36..44, 9..35 -> 9..35
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, networkSlot, 40,
                SlotActionType.SWAP, mc.player); // 40 = slot off-hand w hotbarze
        if (openInventory) closeIfOurs();
    }

    private void closeIfOurs() {
        if (openedByUs && mc.currentScreen != null) {
            mc.player.closeHandledScreen();
            openedByUs = false;
        }
    }

    /** Zwraca indeks w PlayerInventory (0..35) albo -1. */
    private int findTotem() {
        for (int i = 0; i < 36; i++) {
            if (isTotem(mc.player.getInventory().getStack(i))) return i;
        }
        return -1;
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
