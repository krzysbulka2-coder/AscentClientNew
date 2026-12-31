package pl.ascent.client.module;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import pl.ascent.client.setting.*;

/** Zeruje_predkosc opadania przed uderzeniem o ziemie (dzwiek i dzialka). */
public class NoFall extends Module {
    private final NumberSetting minFall = add(new NumberSetting("Min spadek (bloki)", 3, 2, 10, 0.5));
    private final BoolSetting cancelDamage = add(new BoolSetting("Anuluj obrażenia", true));

    public NoFall() { super("NoFall", Category.MOVEMENT); }

    @Override public void onTick() {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        if (mc.player.fallDistance >= minFall.value && mc.player.getVelocity().y < 0) {
            // Serwer widzi gracza na ziemi - fall damage nie zapali sie.
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
            mc.player.fallDistance = 0;
        }
    }
}
