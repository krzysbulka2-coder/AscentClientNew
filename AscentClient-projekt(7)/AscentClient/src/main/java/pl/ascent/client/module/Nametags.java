package pl.ascent.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import pl.ascent.client.render.Draw;
import pl.ascent.client.setting.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Nametags extends Module {
    private static final EquipmentSlot[] ARMOR =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final BoolSetting showName = add(new BoolSetting("Nick", true));
    private final BoolSetting showHp = add(new BoolSetting("HP", true));
    private final BoolSetting showDistance = add(new BoolSetting("Odległość", true));
    private final BoolSetting showPing = add(new BoolSetting("Ping", true));
    private final BoolSetting showArmor = add(new BoolSetting("Zbroja", true));
    private final BoolSetting showDurability = add(new BoolSetting("Durability %", true));
    private final BoolSetting invisible = add(new BoolSetting("Niewidzialni", false));
    private final NumberSetting scale = add(new NumberSetting("Skala", 1, 0.5, 2, 0.1));
    private final ColorSetting nameColor = add(new ColorSetting("Kolor nicku", 0xFFFFFFFF));
    private final BoolSetting hpAuto = add(new BoolSetting("Kolor HP wg życia", true));
    private final ColorSetting hpColor = add(new ColorSetting("Kolor HP", 0xFF55FF55));
    private final ColorSetting distanceColor = add(new ColorSetting("Kolor odległości", 0xFFAAAAAA));
    private final ColorSetting pingColor = add(new ColorSetting("Kolor pingu", 0xFF55FFFF));
    private final ColorSetting background = add(new ColorSetting("Tło", 0x90101014));

    private record Part(String text, int color) {}

    public Nametags() { super("Nametags", Category.VISUALS); }

    @Override public void onHudRender(DrawContext ctx, float delta) {
        List<AbstractClientPlayerEntity> players = new ArrayList<>(mc.world.getPlayers());
        players.removeIf(p -> p == mc.player || !p.isAlive() || p.isInvisible() && !invisible.value);
        // Najblizsi na wierzchu.
        players.sort(Comparator.comparingDouble(
                (AbstractClientPlayerEntity p) -> p.squaredDistanceTo(mc.player)).reversed());
        for (AbstractClientPlayerEntity p : players) {
            float[] pos = Draw.project(p.getLerpedPos(delta).add(0, p.getHeight() + 0.35, 0));
            if (pos != null) drawTag(ctx, p, pos[0], pos[1]);
        }
    }

    private void drawTag(DrawContext ctx, AbstractClientPlayerEntity p, float x, float y) {
        List<Part> parts = new ArrayList<>();
        if (showName.value) parts.add(new Part(p.getName().getString(), nameColor.argb()));
        if (showHp.value) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            float part = Math.max(0f, Math.min(1f, hp / p.getMaxHealth()));
            parts.add(new Part(String.format("%.1f HP", hp), hpAuto.value ? health(part) : hpColor.argb()));
        }
        if (showDistance.value) {
            parts.add(new Part(Math.round(mc.player.distanceTo(p)) + "m", distanceColor.argb()));
        }
        if (showPing.value && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null) parts.add(new Part(entry.getLatency() + "ms", pingColor.argb()));
        }

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale.f(), scale.f(), 1f);

        int top = 0;
        if (!parts.isEmpty()) {
            int width = -4;
            for (Part part : parts) width += mc.textRenderer.getWidth(part.text) + 4;
            int tx = -width / 2;
            ctx.fill(tx - 3, -12, tx + width + 3, 0, background.argb());
            for (Part part : parts) {
                ctx.drawText(mc.textRenderer, part.text, tx, -10, part.color, true);
                tx += mc.textRenderer.getWidth(part.text) + 4;
            }
            top = -13;
        }
        if (showArmor.value) drawArmor(ctx, p, top);
        m.pop();
    }

    private void drawArmor(DrawContext ctx, AbstractClientPlayerEntity p, int top) {
        List<ItemStack> items = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = p.getEquippedStack(slot);
            if (!stack.isEmpty()) items.add(stack);
        }
        int x = -items.size() * 10;
        for (ItemStack stack : items) {
            ctx.drawItem(stack, x + 2, top - 16);
            if (showDurability.value && stack.isDamageable()) {
                float left = 1f - (float) stack.getDamage() / stack.getMaxDamage();
                String text = Math.round(left * 100) + "%";
                MatrixStack m = ctx.getMatrices();
                m.push();
                m.translate(x + 10, top - 22, 0);
                m.scale(0.6f, 0.6f, 1f);
                ctx.drawText(mc.textRenderer, text, -mc.textRenderer.getWidth(text) / 2, 0, health(left), true);
                m.pop();
            }
            x += 20;
        }
    }

    /** 0 = czerwony, 1 = zielony */
    private static int health(float part) {
        return 0xFF000000 | Color.HSBtoRGB(part / 3f, 0.8f, 1f) & 0xFFFFFF;
    }
}
