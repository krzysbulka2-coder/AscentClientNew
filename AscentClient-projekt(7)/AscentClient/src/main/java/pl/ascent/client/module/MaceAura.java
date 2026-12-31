package pl.ascent.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import pl.ascent.client.setting.*;
import java.util.Comparator;

/** Bijе macem-kilofem wszystko w zasiegu, gdy masz go w rece. */
public class MaceAura extends Module {
    private final NumberSetting range = add(new NumberSetting("Zasięg", 3.5, 2, 6, 0.1));
    private final NumberSetting delay = add(new NumberSetting("Opóźnienie (ms)", 150, 0, 500, 10));
    private long last;

    public MaceAura() { super("MaceAura", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;
        if (!(mc.player.getMainHandStack().isOf(Items.MACE) || mc.player.getMainHandStack().isOf(Items.WIND_CHARGE))) return;
        if (!mc.player.getMainHandStack().isOf(Items.MACE)) return;
        long now = System.currentTimeMillis();
        if (now - last < delay.value || mc.player.getAttackCooldownProgress(0f) < 0.95f) return;
        Box box = mc.player.getBoundingBox().expand(range.value);
        LivingEntity t = mc.world.getEntitiesByClass(LivingEntity.class, box, e -> e != mc.player && e.isAlive())
                .stream().min(Comparator.comparingDouble(mc.player::distanceTo)).orElse(null);
        if (t == null) return;
        mc.interactionManager.attackEntity(mc.player, t);
        mc.player.swingHand(Hand.MAIN_HAND);
        last = now;
    }
}
