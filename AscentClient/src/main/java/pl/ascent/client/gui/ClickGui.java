package pl.ascent.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * GUI wzorowane na zrzucie: pasek zakladek u gory, ponizej siatka kart modulow w dwoch kolumnach
 * (nazwa + jednolinijkowy opis), a dla wybranego modulu panel ustawien po prawej.
 * Rysowane bez przycinania (enableScissor) - wszystko jest w obszarze okna, wiec nic nie znika.
 * LPM na karcie: wlacz/wylacz. PPM: wybierz i pokaz ustawienia. Esc lub prawy Ctrl zamyka.
 */
public class ClickGui extends Screen {
    // kolory z logo Grima (fioletowe tlo, jasne karty, akcent rozowy)
    private static final int WINDOW = 0xFF12091F, TOPBAR = 0xFF1A0E2B, CARD = 0xFF241636, CARD_HOVER = 0xFF2E1C44;
    private static final int CARD_ON = 0xFF3A1E5C, CARD_ON_HOVER = 0xFF452270, EDGE = 0xFF3D2460;
    private static final int TEXT = 0xFFF3EEFA, MUTED = 0xFF9A8CAE, DIM = 0xFF6E6084;
    private static final int ACCENT = 0xFFD95CE8, GOOD = 0xFF5BD98A;
    private static final int FIELD = 0xFF1D102E;

    private static final int W = 660, H = 340, TOP = 34, PAD = 10, GAP = 8, FIELD_W = 196;
    private static final int CARD_H = 40, DESC_H = 10;

    private static Category tab = Category.COMBAT;

    /** Zakladka startowa zawsze ma moduly (po zmianach w Modules). */
    private static Category startTab() {
        for (Category c : Category.values()) {
            for (Module m : Modules.ALL) if (m.category == c) return c;
        }
        return Category.COMBAT;
    }
    private static Module picked = null;
    private static int offsetX, offsetY;

    private float s, ox, oy;
    private double grabX, grabY;
    private boolean moving, binding;
    private NumberSetting dragNum;
    private ColorSetting dragColor;
    private int channel;
    private int scroll, panelScroll;
    private int gridX, gridY, gridW, gridH;
    private int panelBox;

    private static final class Hit {
        final int x, y, w, h;
        final Module m;
        Hit(int x, int y, int w, int h, Module m) { this.x = x; this.y = y; this.w = w; this.h = h; this.m = m; }
        boolean has(float px, float py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }
    private final List<Hit> hits = new ArrayList<>();

    public ClickGui() { super(Text.literal("AscentClient")); if (Modules.ALL.stream().noneMatch(m -> m.category == tab)) tab = startTab(); }

    @Override protected void init() { layout(); }
    @Override public boolean shouldPause() { return false; }
    @Override public void removed() { Config.save(); }

    private void layout() {
        s = Math.min(1f, Math.min((width - 8f) / W, (height - 8f) / H));
        ox = Math.max(0, Math.min(width - W * s, (width - W * s) / 2f + offsetX));
        oy = Math.max(0, Math.min(height - H * s, (height - H * s) / 2f + offsetY));
    }
    private float vx(double mx) { return (float) ((mx - ox) / s); }
    private float vy(double my) { return (float) ((my - oy) / s); }

    // ---------- dane modulow ----------

    private List<Module> list() {
        return Modules.ALL.stream().filter(m -> m.category == tab).sorted(Comparator.comparing(m -> m.name)).toList();
    }
    /** Opis modulu pod nazwa (krotki, po angielsku jak w zrzucie). */
    private static String desc(Module m) {
        return switch (m.name) {
            case "KillAura" -> "Automatically attacks nearby targets";
            case "TriggerBot" -> "Attacks when a target is in crosshair";
            case "LEGIT Auto Totem" -> "Opens inventory and puts a totem in off hand";
            case "Auto Totem" -> "Silently moves a totem to off hand";
            case "AutoArmor" -> "Equips the best armor from inventory";
            case "AutoCrystal" -> "Automatically places crystals";
            case "AutoClicker" -> "Clicks for you while holding attack";
            case "ClickAimAssist" -> "Helps aim on click toward the target";
            case "AimAssist" -> "Gently pulls your aim to nearby targets";
            case "ShieldBreaker" -> "Hits a blocking opponent shield";
            case "AntiMisclick" -> "Blocks accidental attacks on friends";
            case "JumpReset" -> "Jumps after being hit to reduce knockback";
            case "ElytraSwap" -> "Swaps chestplate with elytra";
            case "TotemRefill" -> "Refills totems into the hotbar";
            case "Velocity" -> "Shows and tweaks knockback values";
            case "Reach" -> "Interaction reach setting";
            case "WTap" -> "Releases W after hit for more knockback";
            case "WindHop" -> "Jumps with wind charge mid air";
            case "DoubleTap" -> "Performs aerial double jump";
            case "MaceAura" -> "Attacks with Mace automatically";
            case "MaceSwap" -> "Switches to Mace in hotbar";
            case "AutoDoubleHand" -> "Double hands the totem";
            case "AutoPearlCatch" -> "Catches pearls mid air";
            case "AutoStunSlam" -> "Slam after breaking a shield";
            case "Misplace" -> "Marks spots where you are hidden";
            case "AirAnchor" -> "Places anchor in air";
            case "AnchorMacro" -> "Charges and explodes an anchor";
            case "CrystalOptimizer" -> "Optimizes crystal placement";
            case "NoJumpDelay" -> "Removes jump cooldown";
            case "AutoSprint" -> "Always sprints while moving forward";
            case "NoFall" -> "Prevents fall damage";
            case "Tracers" -> "Lines to players through walls";
            case "Nametags" -> "Name, HP, distance, ping and armor";
            case "Hitboxes" -> "Shows enlarged entity hitboxes";
            case "Fullbright" -> "Bright vision in the dark";
            case "Zoom" -> "Zoom with a keybind";
            case "Watermark" -> "Client watermark with FPS";
            case "ChinaHat" -> "Glowing cone hat above the head";
            case "Capes" -> "Custom glowing cape";
            case "Trails" -> "Fading trail behind the player";
            case "Particles" -> "Glowing shaped particles";
            case "NoPush" -> "Ignores entity pushing";
            case "AirStuck" -> "Freezes you in place or hovers";
            case "AutoFishing" -> "Casts and reels the rod at players";
            case "Ambience" -> "Changes sky color";
            case "SwingAnimations" -> "Changes swing animation";
            case "2DESP" -> "2D boxes with health and name";
            case "TargetESP" -> "Highlights your target";
            case "TargetHUD" -> "Target panel in HUD";
            case "BindsHUD" -> "Bound modules list in HUD";
            case "SelfDestruct" -> "Hides or deletes the client";
            default -> m.name;
        };
    }

    // ---------- rysowanie ----------

    private void text(DrawContext c, String str, float x, float y, int color) {
        c.drawText(textRenderer, str, Math.round(x), Math.round(y), color, false);
    }
    private void textRight(DrawContext c, String str, float right, float y, int color) {
        text(c, str, right - textRenderer.getWidth(str), y, color);
    }
    private int small(DrawContext c, String str, float x, float y, int color, float scale) {
        c.getMatrices().push();
        c.getMatrices().translate(x, y, 0);
        c.getMatrices().scale(scale, scale, 1f);
        c.drawText(textRenderer, str, 0, 0, color, false);
        c.getMatrices().pop();
        return Math.round(textRenderer.getWidth(str) * scale);
    }
    private static void box(DrawContext c, float x0, float y0, float x1, float y1, int color) {
        c.fill(Math.round(x0), Math.round(y0), Math.round(x1), Math.round(y1), color);
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        layout();
        float ux = vx(mx), uy = vy(my);
        hits.clear();

        c.fill(0, 0, width, height, 0x99000000);
        c.getMatrices().push();
        c.getMatrices().translate(ox, oy, 0);
        c.getMatrices().scale(s, s, 1f);

        // ramka okna
        box(c, 0, 0, W, H, WINDOW);
        box(c, 0, 0, W, 1, EDGE);
        box(c, 0, H - 1, W, H, EDGE);
        box(c, 0, 0, 1, H, EDGE);
        box(c, W - 1, 0, W, H, EDGE);
        box(c, 0, TOP - 1, W, TOP, EDGE);
        box(c, 0, 0, W, 3, ACCENT);

        drawTopBar(c, ux, uy);

        boolean hasPanel = picked != null;
        gridX = PAD;
        gridY = TOP + PAD;
        gridH = H - gridY - PAD;
        gridW = hasPanel ? W - FIELD_W - PAD * 3 : W - PAD * 2;
        drawGrid(c, ux, uy);
        if (hasPanel) drawPanel(c, ux, uy);

        c.getMatrices().pop();
    }

    private void drawTopBar(DrawContext c, float ux, float uy) {
        // logo: kwadrat z ikonka "A"
        box(c, 12, 8, 30, 26, ACCENT);
        box(c, 15, 11, 27, 23, TOPBAR);
        text(c, "A", 17, 12, ACCENT);

        float tx = 40;
        for (Category cat : Category.values()) {
            int tw = textRenderer.getWidth(cat.title) + 18;
            boolean on = cat == tab;
            boolean hov = ux >= tx && ux < tx + tw && uy >= 8 && uy < 26;
            box(c, tx, 8, tx + tw, 26, on ? ACCENT : hov ? CARD_HOVER : CARD);
            text(c, cat.title, tx + 9, 13, on ? 0xFF160A22 : MUTED);
            tx += tw + 6;
        }
        textRight(c, "1.21.4", W - 10, 13, DIM);
    }

    private void drawGrid(DrawContext c, float ux, float uy) {
        List<Module> mods = list();
        int cols = gridW >= 380 ? 2 : 1;
        int colW = (gridW - GAP * (cols - 1)) / cols;
        int rows = (mods.size() + cols - 1) / cols;
        int total = rows * (CARD_H + GAP) - GAP;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, total - gridH)));

        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int col = i % cols, row = i / cols;
            int x = gridX + col * (colW + GAP);
            int y = gridY + row * (CARD_H + GAP) - scroll;
            if (y + CARD_H <= gridY || y >= gridY + gridH) continue; // poza polem widoku

            boolean hov = ux >= x && ux < x + colW && uy >= Math.max(y, gridY) && uy < Math.min(y + CARD_H, gridY + gridH);
            int bg = m == picked ? (m.enabled ? CARD_ON_HOVER : CARD_HOVER)
                    : m.enabled ? (hov ? CARD_ON_HOVER : CARD_ON) : (hov ? CARD_HOVER : CARD);
            box(c, x, y, x + colW, y + CARD_H, bg);
            if (m.enabled || m == picked) {
                box(c, x, y, x + 3, y + CARD_H, ACCENT);
                box(c, x, y, x + colW, y + 1, EDGE);
                box(c, x, y + CARD_H - 1, x + colW, y + CARD_H, EDGE);
            }
            int nameX = x + 10;
            text(c, m.name, nameX, y + 7, m.enabled ? TEXT : 0xFFD8CCEC);
            if (m.key != -1) textRight(c, keyName(m.key), x + colW - 8, y + 7, DIM);
            small(c, desc(m), nameX, y + 21, m.enabled ? MUTED : DIM, 0.8f);

            if (y >= gridY && y + CARD_H <= gridY + gridH) hits.add(new Hit(x, y, colW, CARD_H, m));
        }
        if (total > gridH) {
            int barH = Math.max(24, gridH * gridH / total);
            int barY = gridY + (gridH - barH) * scroll / Math.max(1, total - gridH);
            box(c, gridX + gridW + 3, barY, gridX + gridW + 5, barY + barH, ACCENT);
        }
    }

    private void drawPanel(DrawContext c, float ux, float uy) {
        int px = W - FIELD_W - PAD;
        int py = TOP + PAD;
        int pw = FIELD_W;
        int ph = H - py - PAD;
        box(c, px, py, px + pw, py + ph, CARD);
        box(c, px, py, px + pw, py + 1, EDGE);
        box(c, px, py + ph - 1, px + pw, py + ph, EDGE);
        box(c, px, py, px + 1, py + ph, EDGE);
        box(c, px + pw - 1, py, px + pw, py + ph, EDGE);

        // naglowek z nazwa i przelacznikiem
        box(c, px + 1, py + 1, px + pw - 1, py + 26, CARD_ON);
        text(c, picked.name, px + 10, py + 9, TEXT);
        switchBox(c, px + pw - 8, py + 8, picked.enabled);
        textRight(c, "ustawienia", px + pw - 32, py + 9, DIM);

        int top = py + 30;
        int visible = py + ph - 8 - top;
        panelBox = visible;
        int content = 18;
        for (Setting st : picked.settings) content += rowH(st);
        panelScroll = Math.max(0, Math.min(panelScroll, Math.max(0, content - visible)));

        // rysujemy tylko wiersze w obszarze panelu - bez scissora
        int y = top - panelScroll;
        int left = px + 8, right = px + pw - 10;
        if (y >= top && y + 18 <= py + ph - 8) {
            text(c, "Bind", left, y + 2, MUTED);
            String bind = binding ? "wciśnij klawisz..." : picked.key == -1 ? "Brak" : keyName(picked.key);
            boolean hov = ux >= left && ux < right && uy >= y && uy < y + 16;
            textRight(c, bind, right, y + 2, binding ? ACCENT : hov ? TEXT : MUTED);
            box(c, left, y + 15, right, y + 16, FIELD);
        }
        y += 18;
        for (Setting st : picked.settings) {
            int rh = rowH(st);
            if (y + rh > top && y < py + ph - 8) drawSetting(c, st, left, right, y, ux, uy);
            y += rh;
        }
        if (content > visible) {
            int barH = Math.max(20, visible * visible / content);
            int barY = top + (visible - barH) * panelScroll / Math.max(1, content - visible);
            box(c, px + pw - 5, barY, px + pw - 3, barY + barH, ACCENT);
        }
    }

    private static int rowH(Setting st) {
        if (st instanceof NumberSetting) return 28;
        if (st instanceof ColorSetting cs) return cs.open ? 66 : 18;
        return 18;
    }

    private void drawSetting(DrawContext c, Setting st, int l, int r, int y, float ux, float uy) {
        boolean hov = ux >= l && ux < r && uy >= y && uy < y + 16;
        if (st instanceof BoolSetting b) {
            text(c, b.name, l, y + 2, b.value ? TEXT : MUTED);
            switchBox(c, r, y + 2, b.value);
        } else if (st instanceof ModeSetting md) {
            text(c, md.name, l, y + 2, hov ? TEXT : MUTED);
            textRight(c, "< " + md.get() + " >", r, y + 2, hov ? ACCENT : TEXT);
        } else if (st instanceof NumberSetting n) {
            text(c, n.name, l, y + 1, MUTED);
            textRight(c, fmt(n.value), r, y + 1, TEXT);
            slider(c, l, r, y + 14, n.fraction());
        } else if (st instanceof ColorSetting cs) {
            text(c, cs.name, l, y + 2, MUTED);
            box(c, r - 24, y + 3, r, y + 12, FIELD);
            box(c, r - 23, y + 4, r - 1, y + 11, cs.argb() | 0xFF000000);
            if (cs.open) colorRows(c, cs, l, r, y + 16);
        }
    }

    private void switchBox(DrawContext c, float right, float y, boolean on) {
        box(c, right - 22, y, right, y + 11, on ? ACCENT : FIELD);
        box(c, on ? right - 10 : right - 20, y + 1, on ? right - 2 : right - 12, y + 10, on ? 0xFF160A22 : DIM);
    }

    private void slider(DrawContext c, int l, int r, int y, float frac) {
        box(c, l, y, r, y + 5, FIELD);
        int f = Math.round(l + (r - l) * Math.max(0, Math.min(1, frac)));
        box(c, l, y, f, y + 5, ACCENT);
        box(c, f - 2, y - 1, f + 2, y + 6, 0xFFFFFFFF);
    }

    private void colorRows(DrawContext c, ColorSetting cs, int l, int r, int y) {
        int bx = l + 50, bw = r - bx - 4;
        String[] names = {"Odcień", "Nasyc.", "Jasn.", "Krycie"};
        for (int i = 0; i < 4; i++) {
            int ry = y + i * 10;
            text(c, names[i], l, ry, DIM);
            int parts = 24;
            for (int k = 0; k < parts; k++) {
                int x0 = bx + bw * k / parts, x1 = bx + bw * (k + 1) / parts;
                c.fill(x0, ry, x1 + 1, ry + 7, 0xFF000000 | colorAt(cs, i, (k + 0.5f) / parts));
            }
            int kx = Math.round(bx + bw * cs.hsba[i]);
            box(c, kx - 1, ry - 1, kx + 1, ry + 8, 0xFFFFFFFF);
        }
        int ry = y + 42;
        text(c, "Rainbow", l, ry, cs.rainbow ? TEXT : MUTED);
        switchBox(c, r, ry, cs.rainbow);
    }

    private static int colorAt(ColorSetting cs, int ch, float t) {
        return switch (ch) {
            case 0 -> Color.HSBtoRGB(t, 1f, 1f);
            case 1 -> Color.HSBtoRGB(cs.hsba[0], t, cs.hsba[2]);
            case 2 -> Color.HSBtoRGB(cs.hsba[0], cs.hsba[1], t);
            default -> Math.round(t * 255) * 0x010101;
        };
    }
    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v).replaceAll("0+$", "");
    }
    private static String keyName(int key) {
        String n = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        return n.length() == 1 ? n.toUpperCase() : n;
    }

    // ---------- mysz i klawiatura ----------

    @Override public boolean mouseClicked(double mx, double my, int button) {
        layout();
        float ux = vx(mx), uy = vy(my);
        binding = false;

        if (ux >= 0 && ux < W && uy >= 0 && uy < TOP) {
            if (button == 0) { moving = true; grabX = mx - ox; grabY = my - oy; }
            float tx = 40;
            for (Category cat : Category.values()) {
                int tw = textRenderer.getWidth(cat.title) + 18;
                if (ux >= tx && ux < tx + tw && uy >= 8 && uy < 26) {
                    if (tab != cat) { tab = cat; scroll = 0; panelScroll = 0; }
                    return true;
                }
                tx += tw + 6;
            }
            return true;
        }
        if (picked != null && ux >= W - FIELD_W - PAD && ux < W && uy >= TOP && uy < H) {
            return clickPanel(ux, uy, button);
        }
        for (Hit h : hits) {
            if (h.has(ux, uy)) {
                if (button == 0) h.m.toggle();
                if (picked != h.m) { picked = h.m; panelScroll = 0; }
                return true;
            }
        }
        return true; // klik w oknie nie przelatuje do gry
    }

    private boolean clickPanel(float ux, float uy, int button) {
        int px = W - FIELD_W - PAD, py = TOP + PAD;
        int pw = FIELD_W, ph = H - py - PAD;
        if (uy >= py && uy < py + 26) { picked.toggle(); return true; }
        int top = py + 30;
        int y = top - panelScroll;
        int left = px + 8, right = px + pw - 10;
        if (uy >= y && uy < y + 18) {
            if (button == 1) picked.key = -1; else binding = true;
            return true;
        }
        y += 18;
        for (Setting st : picked.settings) {
            int rh = rowH(st);
            if (uy >= y && uy < y + rh) {
                if (st instanceof BoolSetting b) b.value = !b.value;
                else if (st instanceof ModeSetting md) md.cycle(button == 1 ? -1 : 1);
                else if (st instanceof NumberSetting n) { dragNum = n; drag(ux); }
                else if (st instanceof ColorSetting cs) {
                    if (!cs.open) { cs.open = true; return true; }
                    if (uy >= y + 56) cs.rainbow = !cs.rainbow;
                    else if (uy >= y + 16) {
                        dragColor = cs;
                        channel = Math.max(0, Math.min(3, (int) ((uy - y - 16) / 10)));
                        drag(ux);
                    } else cs.open = false;
                }
                return true;
            }
            y += rh;
        }
        return false;
    }

    private void drag(float ux) {
        int left = W - FIELD_W - PAD + 8, right = W - 10;
        if (dragNum != null) {
            dragNum.set(dragNum.min + Math.max(0, Math.min(1, (ux - left) / (float) (right - left))) * (dragNum.max - dragNum.min));
        } else if (dragColor != null) {
            int bx = left + 50, bw = right - bx - 4;
            dragColor.hsba[channel] = Math.max(0, Math.min(1, (ux - bx) / bw));
        }
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        layout();
        if (moving) {
            offsetX = (int) Math.round(mx - grabX - (width - W * s) / 2f);
            offsetY = (int) Math.round(my - grabY - (height - H * s) / 2f);
            layout();
        } else {
            drag(vx(mx));
        }
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int button) {
        moving = false;
        dragNum = null;
        dragColor = null;
        return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        layout();
        float ux = vx(mx);
        if (picked != null && ux >= W - FIELD_W - PAD) panelScroll -= (int) Math.round(vertical * 18);
        else scroll -= (int) Math.round(vertical * 30);
        return true;
    }

    @Override public boolean keyPressed(int key, int scancode, int modifiers) {
        if (binding && picked != null) {
            boolean clear = key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_DELETE;
            if (key != AscentClient.GUI_KEY) picked.key = clear ? -1 : key;
            binding = false;
            return true;
        }
        if (key == AscentClient.GUI_KEY || key == GLFW.GLFW_KEY_ESCAPE || AscentClient.terminated) { close(); return true; }
        return super.keyPressed(key, scancode, modifiers);
    }
}
