package pl.ascent.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.ascent.client.AscentClient;
import pl.ascent.client.Config;
import pl.ascent.client.module.Category;
import pl.ascent.client.module.Module;
import pl.ascent.client.module.Modules;
import pl.ascent.client.setting.*;

import java.awt.Color;
import java.util.List;

/** LPM na module: wlacz/wylacz. PPM na module: rozwin/ukryj jego ustawienia. Esc lub prawy Ctrl zamyka GUI. */
public class ClickGui extends Screen {
    private static final int BG_TOP = 0xF214141B, BG_BOTTOM = 0xF20C0D12, TABS_BG = 0xFF111218;
    private static final int CARD = 0xFF1B1C24, HOVER = 0xFF252732, TRACK = 0xFF30323F;
    private static final int TEXT = 0xFFF2F3F7, MUTED = 0xFF8B8EA0, MUTED2 = 0xFF5D6072;
    private static final int HEADER = 32, LIST = 146;
    private static final float SCALE = 0.85f;
    private static final String[] CHANNELS = {"O", "N", "J", "K"};

    // Pamietane miedzy otwarciami.
    private static Category tab = Category.COMBAT;
    private static int offsetX, offsetY;

    // uklad wirtualny: przeliczany na piksele w layout()
    private int x, y, w, h, scroll, visible;
    private float s, ox, oy;
    private boolean moving, binding;
    private double grabX, grabY;
    private NumberSetting dragged;
    private ColorSetting dragColor;
    private int channel;

    public ClickGui() { super(Text.literal("AscentClient")); }

    @Override protected void init() { layout(); }
    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }

    private void layout() {
        w = Math.min(400, width - 16);
        h = Math.min(276, height - 16);
        s = Math.min(SCALE, Math.min((width - 16f) / w, (height - 16f) / h));
        ox = (width - w * s) / 2f + offsetX;
        oy = (height - h * s) / 2f + offsetY;
        ox = Math.max(0, Math.min(width - w * s, ox));
        oy = Math.max(0, Math.min(height - h * s, oy));
        x = (int) ox;
        y = (int) oy;
    }

    private List<Module> modules() {
        return Modules.ALL.stream().filter(m -> m.category == tab).toList();
    }
    private int listTop() { return HEADER + 12; }
    private int panelX() { return 12 + LIST + 10; }
    private int contentTop() { return HEADER + 10; }
    private float ux(double mx) { return (float) ((mx - ox) / s); }
    private float uy(double my) { return (float) ((my - oy) / s); }
    private static boolean in(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    static int alpha(int argb, float mul) {
        return Math.round((argb >>> 24) * Math.max(0f, Math.min(1f, mul))) << 24 | argb & 0xFFFFFF;
    }
    private static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) + ((b >> 16 & 255) - (a >> 16 & 255)) * t);
        int g = (int) ((a >> 8 & 255) + ((b >> 8 & 255) - (a >> 8 & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return r << 16 | g << 8 | bl;
    }
    /** Akcent od jasnego do ciemniejszego wg czasu (delikatne tętno). */
    public static int pulse() {
        int c = ACCENT.argb() & 0xFFFFFF;
        return mix(c | 0xFFFFFF, c, (float) (0.35 + 0.35 * Math.sin(System.currentTimeMillis() / 900.0)));
    }
    public static ColorSetting accentSetting() { return ACCENT; }

    // ---------- rysowanie ----------

    private int track(float bright) {
        int a = pulse();
        int r = Math.min(255, (a >> 16 & 255) * 40 / 255 + Math.round(bright * 40));
        int g = Math.min(255, (a >> 8 & 255) * 40 / 255 + Math.round(bright * 44));
        int bl = Math.min(255, (a & 255) * 40 / 255 + Math.round(bright * 64) + 40);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    private void text(DrawContext c, String str, float tx, float ty, int color) {
        c.drawText(textRenderer, str, Math.round(tx), Math.round(ty), color, false);
    }
    private void textRight(DrawContext c, String str, float right, float ty, int color) {
        text(c, str, right - textRenderer.getWidth(str), ty, color);
    }
    private static final ColorSetting ACCENT = new ColorSetting("Kolor akcentu", 0xFF8B5CF6);

    /**
     * Zaokrąglony prostokąt z płynnym rogiem. Kanwa GUI nie ma alfy w fill, więc zaokrąglenie robimy "cięciem"
     * tła: wirtualne okno rysujemy najpierw w prostokącie koloru tła, a rogi ściągają kroki o grubości 1px.
     */
    private void roundFill(DrawContext c, int z, float x0, float y0, float x1, float y1, float radius, int color) {
        if (x1 - x0 <= 0 || y1 - y0 <= 0) return;
        float r = Math.min(radius, Math.min((x1 - x0) / 2, (y1 - y0) / 2));
        int ix0 = Math.round(x0), ix1 = Math.round(x1), iy0 = Math.round(y0), iy1 = Math.round(y1);
        c.fill(ix0 + (int) r, iy0, ix1 - (int) r, iy1, color);
        int steps = (int) Math.ceil(r);
        for (int i = 0; i < steps; i++) {
            float t = (i + 0.5f) / steps;
            int inset = Math.round(r * (1 - (float) Math.sqrt(Math.max(0, 1 - t * t))));
            c.fill(ix0 + inset, iy0 + i, ix1 - inset, iy0 + i + 1, color);
            c.fill(ix0 + inset, iy1 - i - 1, ix1 - inset, iy1 - i, color);
        }
        // środek pomiędzy łukami
        c.fill(ix0, iy0 + steps, ix1, iy1 - steps, color);
    }
    private void roundOutline(DrawContext c, int z, float x0, float y0, float x1, float y1, int color) {
        float r = Math.min(6f, Math.min((x1 - x0) / 2, (y1 - y0) / 2));
        int ix0 = Math.round(x0), ix1 = Math.round(x1), iy0 = Math.round(y0), iy1 = Math.round(y1);
        c.fill(ix0 + (int) r, iy0, ix1 - (int) r, iy0 + 1, color);
        c.fill(ix0 + (int) r, iy1 - 1, ix1 - (int) r, iy1, color);
        c.fill(ix0, iy0 + (int) r, ix0 + 1, iy1 - (int) r, color);
        c.fill(ix1 - 1, iy0 + (int) r, ix1, iy1 - (int) r, color);
        int steps = (int) Math.ceil(r);
        for (int i = 0; i < steps; i++) {
            float t = (i + 0.5f) / steps;
            int inset = Math.round(r * (1 - (float) Math.sqrt(Math.max(0, 1 - t * t))));
            c.fill(ix0 + inset, iy0 + i, ix0 + inset + 1, iy0 + i + 1, color);
            c.fill(ix1 - inset - 1, iy0 + i, ix1 - inset, iy0 + i + 1, color);
            c.fill(ix0 + inset, iy1 - i - 1, ix0 + inset + 1, iy1 - i, color);
            c.fill(ix1 - inset - 1, iy1 - i - 1, ix1 - inset, iy1 - i, color);
        }
    }
    @Override public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        float ux = ux(mx), uy = uy(my);
        c.fill(0, 0, width, height, 0x66000000);

        // cień + okno
        for (int i = 3; i >= 1; i--) {
            roundFill(c, -3, x - i * 2, y - i * 2, x + w * s + i * 2, y + h * s + i * 2, 14, 0x30000000);
        }
        c.getMatrices().push();
        c.getMatrices().translate(ox, oy, 0);
        c.getMatrices().scale(s, s, 1f);

        // obudowa: gradient + pasek akcentu
        c.fillGradient(RenderLayer.getGui(), 0, 0, w, h, BG_TOP, BG_BOTTOM, 0);
        c.fillGradient(RenderLayer.getGui(), 0, 0, w, 3, pulse(), pulse(), 0);
        c.fill(0, HEADER + 11, w, HEADER + 12, 0xFF262835);
        roundOutline(c, 0, 0, 0, w, h, 0xFF2B2D3A);

        // nagłówek
        roundFill(c, 6, 12, 8, 20, 16, 4, pulse());
        roundFill(c, 7, 14, 10, 18, 14, 2, 0xFFFFFFFF);
        text(c, "Ascent", 26, 10, TEXT);
        text(c, "Client", 26 + textRenderer.getWidth("Ascent") + 2, 10, pulse());
        textRight(c, "1.21.4  ·  prawy Ctrl", w - 12, 11, MUTED2);

        // pigułki zakładek
        float tx = 12, ty = HEADER + 12;
        for (Category cat : Category.values()) {
            int tw = textRenderer.getWidth(cat.title) + 20;
            boolean on = cat == tab;
            boolean hov = in(ux, uy, tx, ty, tw, 20);
            if (on) {
                roundFill(c, 2, tx, ty, tx + tw, ty + 20, 10, alpha(pulse(), 0.22f));
                roundOutline(c, 3, tx, ty, tx + tw, ty + 20, pulse());
            } else if (hov) roundFill(c, 2, tx, ty, tx + tw, ty + 20, 10, HOVER);
            text(c, cat.title, tx + 10, ty + 6, on ? 0xFFFFFFFF : MUTED);
            tx += tw + 6;
        }
        textRight(c, "LPM: włącz  ·  PPM: ustawienia", w - 12, HEADER + 18, MUTED2);

        // lista modułów
        float lx = 12, lw = LIST, ly0 = listTop();
        visible = h - 14 - listTop();
        int contentH = 0;
        for (Module m : modules()) contentH += 26;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, contentH - visible)));
        c.enableScissor(x, y + Math.round(listTop() * s), x + Math.round((12 + lw) * s), y + Math.round(h * s) - 4);
        float ly = ly0 - scroll;
        for (Module m : modules()) {
            boolean hov = in(ux, uy, lx, ly, lw, 24) && uy > listTop() - 2 && uy < h - 12;
            float cardTop = ly, cardH = 24;
            if (m.enabled) {
                roundFill(c, 2, lx, ly, lx + lw, ly + cardH, 8, alpha(pulse(), 0.16f));
                roundOutline(c, 3, lx, ly, lx + lw, ly + cardH, 8, alpha(pulse(), 0.55f));
            } else roundFill(c, 2, lx, ly, lx + lw, ly + cardH, 8, hov ? HOVER : CARD);
            roundFill(c, 4, lx + 8, ly + 9, lx + 11, ly + 15, 1.5f, m.enabled ? pulse() : MUTED2);
            text(c, m.name, lx + 18, ly + 8, m.enabled ? TEXT : 0xFFB0B3C2);
            if (m.key != -1) {
                String k = keyName(m.key);
                float kw = textRenderer.getWidth(k) + 10;
                roundFill(c, 4, lx + lw - kw - 8, ly + 5, lx + lw - 8, ly + 19, 6, track(m.enabled ? 0.45f : 0.18f));
                text(c, k, lx + lw - kw - 3, ly + 8, m.enabled ? 0xFFFFFFFF : MUTED);
            }
            if (m == selected) roundFill(c, 4, lx + lw - 4, ly + 9, lx + lw - 2, ly + 15, 1, pulse());
            ly += 26;
        }
        c.disableScissor();

        // prawy panel
        if (selected != null) drawPanel(c, ux, uy, mx, my);
        c.getMatrices().pop();
    }

    // ---------- prawy panel: ustawienia modulu ----------

    private static int rowH(Setting st) {
        if (st instanceof BoolSetting) return 18;
        if (st instanceof NumberSetting) return 26;
        if (st instanceof ModeSetting) return 18;
        if (st instanceof ColorSetting cs) return cs.open ? 62 : 18;
        return 18;
    }
    private int panelH(Module m) {
        int sum = 26; // tytul + przelacznik
        for (Setting st : m.settings) sum += rowH(st);
        return sum;
    }

    private void drawPanel(DrawContext c, float ux, float uy, int mx, int my) {
        float px = panelX(), pw = w - 12 - px;
        float top = contentTop();
        roundFill(c, 2, px, top, px + pw, top + panelH(selected), 10, CARD);
        roundOutline(c, 3, px, top, px + pw, top + panelH(selected), 10, 0xFF2B2D3A);
        float right = px + pw - 10, left = px + 10;
        text(c, selected.name, left, top + 8, TEXT);
        switchAt(c, right, top + 7, selected.enabled);
        float y = top + 26;
        float iw = pw - 20;
        // Bind
        text(c, "Bind", left, y + 2, MUTED);
        boolean hovBind = in(ux, uy, px + 2, y, pw - 4, 16);
        String bind = binding ? "wciśnij klawisz..." : selected.key == -1 ? "Brak" : keyName(selected.key);
        textRight(c, bind, right, y + 2, binding ? pulse() : hovBind ? TEXT : MUTED);
        y += 18;
        for (Setting st : selected.settings) {
            drawSetting(c, st, left, right, y, iw, ux, uy);
            y += rowH(st);
        }
    }

    private void drawSetting(DrawContext c, Setting st, float left, float right, float y, float iw, float ux, float uy) {
        if (st instanceof BoolSetting b) {
            text(c, b.name, left, y + 3, b.value ? TEXT : MUTED);
            switchAt(c, right, y + 5, b.value);
        } else if (st instanceof ModeSetting md) {
            boolean hov = in(ux, uy, left, y, iw, 16);
            text(c, md.name, left, y + 3, hov ? TEXT : MUTED);
            textRight(c, "‹ " + md.get() + " ›", right, y + 3, hov ? 0xFFFFFFFF : TEXT);
            c.fill(Math.round(left), Math.round(y + 15), Math.round(right), Math.round(y + 16), 0x14FFFFFF);
        } else if (st instanceof NumberSetting n) {
            text(c, n.name, left, y + 1, MUTED);
            textRight(c, fmt(n.value), right, y + 1, TEXT);
            slider(c, left, right, y + 13, n.fraction());
        } else if (st instanceof ColorSetting cs) {
            text(c, cs.name, left, y + 2, MUTED);
            boolean hov = in(ux, uy, right - 30, y - 1, 30, 14);
            roundFill(c, 4, right - 26, y + 2, right - 4, y + 12, 2, cs.argb() | 0xFF000000);
            if (hov) roundOutline(c, 5, right - 27, y + 1, right - 3, y + 13, 0xFFFFFFFF);
            if (cs.open) colorRows(c, cs, left, right, y + 18);
        }
    }

    private void slider(DrawContext c, float left, float right, float y, float frac) {
        float kw = right - left;
        int z = 3;
        roundFill(c, z, left, y, right, y + 4, 2, TRACK);
        float filled = left + kw * Math.max(0, Math.min(1, frac));
        if (filled - left > 1) roundFill(c, z + 1, left, y, filled, y + 4, 2, pulse());
        roundFill(c, z + 2, filled - 2.5f, y - 1.5f, filled + 2.5f, y + 5.5f, 3, 0xFFFFFFFF);
    }

    private void switchAt(DrawContext c, float right, float y, boolean on) {
        float x0 = right - 18, y0 = y;
        roundFill(c, 3, x0, y0, x0 + 18, y0 + 10, 5, on ? pulse() : TRACK);
        roundFill(c, 4, on ? x0 + 9 : x0 + 2, y0 + 2, on ? x0 + 16 : x0 + 9, y0 + 8, 3, on ? 0xFFFFFFFF : MUTED);
    }

    private void colorRows(DrawContext c, ColorSetting cs, float left, float right, float y) {
        roundFill(c, 3, left - 4, y - 2, right + 2, y + 58, 5, 0xFF14151B);
        float bx = left + 16, bw = right - bx - 12;
        for (int i = 0; i < 4; i++) {
            text(c, CHANNELS[i], left, y + i * 11 + 1, MUTED2);
            c.fillGradient(RenderLayer.getGui(), Math.round(bx), Math.round(y + i * 11 + 2), Math.round(bx + bw / 2), Math.round(y + i * 11 + 8),
                    colorAt(cs, i, 0f), colorAt(cs, i, 0.5f), 0);
            c.fillGradient(RenderLayer.getGui(), Math.round(bx + bw / 2), Math.round(y + i * 11 + 2), Math.round(bx + bw), Math.round(y + i * 11 + 8),
                    colorAt(cs, i, 0.5f), colorAt(cs, i, 1f), 0);
            float kx = bx + cs.hsba[i] * (bw - 3);
            roundFill(c, 6, kx, y + i * 11, kx + 3, y + i * 11 + 10, 1.5f, 0xFFFFFFFF);
        }
        float ry = y + 44;
        text(c, "Rainbow", left, ry + 1, cs.rainbow ? TEXT : MUTED);
        switchAt(c, right, ry + 2, cs.rainbow);
    }
    private static int colorAt(ColorSetting cs, int ch, float t) {
        return switch (ch) {
            case 0 -> 0xFF000000 | Color.HSBtoRGB(t, 1f, 1f);
            case 1 -> 0xFF000000 | Color.HSBtoRGB(cs.hsba[0], t, cs.hsba[2]);
            case 2 -> 0xFF000000 | Color.HSBtoRGB(cs.hsba[0], cs.hsba[1], t);
            default -> 0xFF000000 | Math.round(t * 255) * 0x010101;
        };
    }
    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v).replaceAll("0$", "");
    }
    private static String keyName(int key) {
        String name = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        return name.length() == 1 ? name.toUpperCase() : name;
    }

    // ---------- mysz i klawiatura ----------

    @Override public boolean mouseClicked(double mx, double my, int button) {
        layout();
        float ux = ux(mx), uy = uy(my);
        binding = false;
        if (in(ux, uy, 0, 0, w, HEADER)) {
            if (button == 0) {
                moving = true;
                grabX = mx - ox;
                grabY = my - oy;
            }
            return true;
        }
        float tx = 12, ty = HEADER + 12;
        for (Category cat : Category.values()) {
            int tw = textRenderer.getWidth(cat.title) + 20;
            if (in(ux, uy, tx, ty, tw, 20)) {
                if (tab != cat) { tab = cat; scroll = 0; selected = modules().isEmpty() ? null : modules().get(0); }
                return true;
            }
            tx += tw + 6;
        }
        if (uy < listTop() - 2 || uy > h - 12) return false;
        float ly = listTop() - scroll;
        for (Module m : modules()) {
            if (in(ux, uy, 12, ly, LIST, 24)) {
                if (button == 0) { m.toggle(); selected = m; }
                else if (button == 1) { selected = m; }
                return true;
            }
            ly += 26;
        }
        if (selected != null && ux >= panelX()) return clickPanel(ux, uy, button);
        return false;
    }

    private boolean clickPanel(float ux, float uy, int button) {
        float px = panelX(), pw = w - 12 - px;
        float top = contentTop();
        if (uy < top || uy > top + panelH(selected)) return false;
        float right = px + pw - 10, left = px + 10, iw = pw - 20;
        if (uy < top + 22) { if (button == 0) selected.toggle(); return true; }
        float y = top + 26;
        if (uy < y + 18) {
            if (button == 1) selected.key = -1; else binding = true;
            return true;
        }
        y += 18;
        for (Setting st : selected.settings) {
            int rh = rowH(st);
            if (uy >= y && uy < y + rh) {
                if (st instanceof BoolSetting b) b.value = !b.value;
                else if (st instanceof ModeSetting md) md.cycle(button == 1 ? -1 : 1);
                else if (st instanceof NumberSetting n) { dragged = n; drag(ux); }
                else if (st instanceof ColorSetting cs) {
                    if (!cs.open) { cs.open = true; return true; }
                    if (uy >= y + 46) cs.rainbow = !cs.rainbow;
                    else if (uy >= y + 18) {
                        int row = (int) ((uy - y) / 11);
                        dragged = null;
                        dragColor = cs;
                        channel = Math.max(0, Math.min(3, row));
                        drag(ux);
                    }
                }
                return true;
            }
            y += rh;
        }
        return false;
    }

    private void drag(float ux) {
        float px = panelX(), pw = w - 12 - px;
        float left = px + 10, right = px + pw - 10;
        if (dragged instanceof NumberSetting n) {
            n.set(n.min + Math.max(0, Math.min(1, (ux - left) / (right - left))) * (n.max - n.min));
        } else if (dragColor != null) {
            float bx = left + 16, bw = right - bx - 12;
            dragColor.hsba[channel] = Math.max(0, Math.min(1, (ux - bx) / (bw - 3)));
        }
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        layout();
        if (moving) {
            offsetX = (int) Math.round(mx - grabX - (width - w * s) / 2f);
            offsetY = (int) Math.round(my - grabY - (height - h * s) / 2f);
            layout();
        } else drag(ux(mx));
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int button) {
        moving = false;
        dragged = null;
        dragColor = null;
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        layout();
        scroll -= (int) Math.round(vertical * 20);
        return true;
    }

    @Override public boolean keyPressed(int key, int scancode, int modifiers) {
        if (binding && selected != null) {
            boolean clear = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE;
            if (key != AscentClient.GUI_KEY) selected.key = clear ? -1 : key;
            binding = false;
            return true;
        }
        if (key == AscentClient.GUI_KEY || key == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(key, scancode, modifiers);
    }
}
