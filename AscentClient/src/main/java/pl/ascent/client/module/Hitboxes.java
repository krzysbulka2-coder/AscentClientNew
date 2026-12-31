package pl.ascent.client.module;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/** Ramki na hitboxach graczy i mobow, z opcja powiekszenia. */
public class Hitboxes extends Module {
    private final NumberSetting extra = add(new NumberSetting("Powiekszenie", 0, 0, 1, 0.05));
    private final BoolSetting players = add(new BoolSetting("Gracze", true));
    private final BoolSetting mobs = add(new BoolSetting("Moby", true));
    private final NumberSetting range = add(new NumberSetting("Zasięg", 32, 4, 64, 4));
    private final ColorSetting playerColor = add(new ColorSetting("Kolor gracza", 0xFF22D3EE));
    private final ColorSetting mobColor = add(new ColorSetting("Kolor moba", 0xFFF97316));
    private final BoolSetting hp = add(new BoolSetting("Kolor wg HP", false));

    public Hitboxes() { super("Hitboxes", Category.VISUALS); }

    @Override public void onWorldRender(Frame frame) {
        List<Entity> targets = new ArrayList<>(mc.world.getPlayers());
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity)) continue;
            if (e == mc.player || targets.contains(e)) continue;
            if (mobs.value) targets.add(e);
        }
        Vec3d cam = frame.cam();
        for (Entity e : targets) {
            if (e == mc.player || !e.isAlive()) continue;
            boolean player = e instanceof AbstractClientPlayerEntity;
            if (player ? !players.value : !mobs.value) continue;
            if (mc.player.distanceTo(e) > range.value) continue;
            float grow = extra.f() / 2f;
            Vec3d pos = e.getLerpedPos(frame.delta()).subtract(cam);
            double hw = e.getWidth() / 2.0 + grow;
            int color = player ? playerColor.argb() : mobColor.argb();
            if (hp.value && e instanceof LivingEntity le) {
                float part = Math.max(0f, Math.min(1f, le.getHealth() / le.getMaxHealth()));
                color = 0xFF000000 | Color.HSBtoRGB(part / 3f, 0.85f, 1f);
            }
            Draw.boundingBox(pos.add(-hw, -grow, -hw), (float) (hw * 2), e.getHeight() + grow * 2, color, 1.5f);
        }
    }
}
