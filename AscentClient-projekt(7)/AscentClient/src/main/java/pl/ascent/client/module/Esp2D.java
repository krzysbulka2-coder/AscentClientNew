package pl.ascent.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.setting.*;

/** 2D ESP: prostokaty na graczach z ich imieniem i HP. */
public class Esp2D extends Module {
    private final ColorSetting color = add(new ColorSetting("Kolor", 0xFF22D3EE));
    private final BoolSetting health = add(new BoolSetting("Pasek HP", true));
    private final BoolSetting name = add(new BoolSetting("Nick", true));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 64, 8, 128, 4));

    public Esp2D() { super("2DESP", Category.VISUALS); }

    @Override public void onHudRender(DrawContext ctx, float delta) {
        if (mc.player == null || mc.world == null) return;
        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || mc.player.distanceTo(p) > range.value) continue;
            float[] top = Draw.project(p.getLerpedPos(delta).add(0, p.getHeight(), 0));
            float[] bottom = Draw.project(p.getLerpedPos(delta));
            if (top == null || bottom == null) continue;
            float h = bottom[1] - top[1];
            float w = Math.max(6, p.getWidth() / 0.6f * h * 0.5f);
            int x0 = Math.round(top[0] - w / 2), x1 = Math.round(top[0] + w / 2);
            int y0 = Math.round(top[1]), y1 = Math.round(bottom[1]);
            int c = color.argb();
            ctx.fill(x0, y0, x1, y0 + 1, c); ctx.fill(x0, y1 - 1, x1, y1, c);
            ctx.fill(x0, y0, x0 + 1, y1, c); ctx.fill(x1 - 1, y0, x1, y1, c);
            if (health.value) {
                float part = Math.max(0f, Math.min(1f, p.getHealth() / p.getMaxHealth()));
                ctx.fill(x0 - 3, y0, x0 - 1, y1, 0xFF202020);
                ctx.fill(x0 - 3, Math.round(y1 - (y1 - y0) * part), x0 - 1, y1, 0xFF55FF55);
            }
            if (name.value) {
                String t = p.getName().getString();
                ctx.drawText(mc.textRenderer, t, Math.round(top[0]) - mc.textRenderer.getWidth(t) / 2, y0 - 10, 0xFFFFFFFF, true);
            }
        }
    }
}
