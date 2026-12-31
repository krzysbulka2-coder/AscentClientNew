package pl.ascent.client.module;

import net.minecraft.client.gui.DrawContext;
import pl.ascent.client.setting.*;

/** Napis w rogu ekranu: nazwa klienta, FPS, liczba modulow. */
public class Watermark extends Module {
    private final ModeSetting corner = add(new ModeSetting("Róg", "Lewy górny", "Prawy górny", "Lewy dolny", "Prawy dolny"));
    private final BoolSetting fps = add(new BoolSetting("FPS", true));
    private final BoolSetting modules = add(new BoolSetting("Liczba modułów", true));
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xFF8B5CF6));

    public Watermark() { super("Watermark", Category.VISUALS); }

    @Override public void onHudRender(DrawContext ctx, float delta) {
        String name = "Ascent", client = "Client";
        String rest = "";
        if (fps.value) rest += "  " + mc.getCurrentFps() + " FPS";
        if (modules.value) rest += "  " + Modules.ALL.stream().filter(m -> m.enabled).count() + " modów";
        int w = mc.getWindow().getScaledWidth(), h = mc.getWindow().getScaledHeight();
        int tw = mc.textRenderer.getWidth(name + client + rest) + 12;
        int x = corner.index == 0 || corner.index == 2 ? 4 : w - tw - 4;
        int y = corner.index <= 1 ? 4 : h - 16;
        ctx.fill(x, y, x + tw, y + 14, 0xA0101014);
        ctx.fill(x, y, x + 2, y + 14, color.argb());
        int tx = x + 6;
        ctx.drawText(mc.textRenderer, name, tx, y + 3, 0xFFFFFFFF, false);
        tx += mc.textRenderer.getWidth(name);
        ctx.drawText(mc.textRenderer, client, tx, y + 3, color.argb(), false);
        tx += mc.textRenderer.getWidth(client);
        ctx.drawText(mc.textRenderer, rest, tx, y + 3, 0xFFB0B3C2, false);
    }
}
