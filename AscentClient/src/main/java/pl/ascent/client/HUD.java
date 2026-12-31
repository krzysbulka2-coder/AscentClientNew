package pl.ascent.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import pl.ascent.client.gui.ClickGui;
import pl.ascent.client.module.Module;
import pl.ascent.client.module.Modules;
import pl.ascent.client.module.Watermark;
import pl.ascent.client.setting.ColorSetting;

import java.util.List;

/** Rysuje HUD: watermark, target, notyfikacje i bindy. */
public final class HUD {
    private HUD() {}

    // --- notyfikacje ---
    private static final class Note { final String text; final long born; Note(String t, long b) { text = t; born = b; } }
    private static final java.util.ArrayList<Note> NOTES = new java.util.ArrayList<>();

    public static void notify(String text) { NOTES.add(new Note(text, System.currentTimeMillis())); }

    public static void render(DrawContext ctx, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int accent = ClickGui.pulse() | 0xFF000000;

        if (Modules.WATERMARK.enabled) drawWatermark(ctx, mc, w, accent);
        if (Modules.TARGET_HUD.enabled) drawTarget(ctx, mc, w, accent);
        drawNotes(ctx, mc, w, accent);
        if (Modules.BINDS_HUD.enabled) drawBinds(ctx, mc, w, accent);
    }

    private static void drawWatermark(DrawContext c, MinecraftClient mc, int w, int accent) {
        String name = "Ascent", client = "Client";
        String rest = "  " + mc.getCurrentFps() + " FPS";
        int tw = mc.textRenderer.getWidth(name + client + rest) + 12;
        int x = w - tw - 6, y = 6;
        c.fill(x, y, x + tw, y + 16, 0xC0101020);
        c.fill(x, y, x + 3, y + 16, accent);
        c.drawText(mc.textRenderer, name, x + 7, y + 4, 0xFFFFFFFF, false);
        c.drawText(mc.textRenderer, client, x + 7 + mc.textRenderer.getWidth(name), y + 4, accent, false);
        c.drawText(mc.textRenderer, rest, x + 7 + mc.textRenderer.getWidth(name + client), y + 4, 0xFFB9B2CE, false);
    }

    private static void drawTarget(DrawContext c, MinecraftClient mc, int w, int accent) {
        LivingEntity t = (mc.targetedEntity instanceof LivingEntity le && le != mc.player) ? le : null;
        if (t == null) return;
        int x = 6, y = w / 2 + 20;
        c.fill(x, y, x + 128, y + 40, 0xC0101020);
        c.fill(x, y, x + 3, y + 40, accent);
        c.drawText(mc.textRenderer, t.getName().getString(), x + 8, y + 5, 0xFFFFFFFF, false);
        float hp = t.getHealth(), max = t.getMaxHealth();
        c.fill(x + 8, y + 20, x + 120, y + 25, 0xFF2C2140);
        c.fill(x + 8, y + 20, x + 8 + Math.round(112 * Math.max(0, Math.min(1, hp / max))), y + 25, 0xFFFF4D6D);
        c.drawText(mc.textRenderer, String.format("%.1f / %.0f HP", hp, max), x + 8, y + 28, 0xFFB9B2CE, false);
    }

    private static void drawNotes(DrawContext c, MinecraftClient mc, int w, int accent) {
        long now = System.currentTimeMillis();
        NOTES.removeIf(n -> now - n.born > 3000);
        int y = 6;
        for (int i = NOTES.size() - 1; i >= 0; i--) {
            Note n = NOTES.get(i);
            float k = Math.min(1f, (now - n.born) / 200f) * Math.min(1f, (3000 - (now - n.born)) / 400f);
            int tw = mc.textRenderer.getWidth(n.text) + 16;
            int x = w - tw - 6;
            int bg = ((int) (0xC0 * Math.max(0, k))) << 24 | 0x101020;
            c.fill(x, y, x + tw, y + 16, bg);
            c.fill(x, y, x + 2, y + 16, accent);
            c.drawText(mc.textRenderer, n.text, x + 8, y + 4, 0xFFFFFFFF, false);
            y += 20;
        }
    }

    private static void drawBinds(DrawContext c, MinecraftClient mc, int w, int accent) {
        int y = w / 2 - 20;
        int x = 6;
        int count = 0;
        for (Module m : Modules.ALL) {
            if (!m.enabled || m.key == -1) continue;
            String k = net.minecraft.client.util.InputUtil.fromKeyCode(m.key, 0).getLocalizedText().getString();
            String line = "[" + k + "]  " + m.name;
            int tw = mc.textRenderer.getWidth(line) + 12;
            c.fill(x, y, x + tw, y + 14, 0xA0101020);
            c.fill(x, y, x + 2, y + 14, accent);
            c.drawText(mc.textRenderer, line, x + 6, y + 3, 0xFFEDE9F7, false);
            y += 16;
            if (++count >= 10) break;
        }
    }

    private static final List<Module> IGNORED = List.of();
}
