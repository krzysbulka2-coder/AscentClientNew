package pl.ascent.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.ascent.client.module.Modules;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow private int jumpingCooldown;

    /** Gra po skoku ustawia 10 tickow przerwy; zerujemy ja tylko dla lokalnego gracza. */
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void ascent$noJumpDelay(CallbackInfo ci) {
        if (Modules.NO_JUMP_DELAY.enabled && (Object) this == MinecraftClient.getInstance().player) {
            jumpingCooldown = 0;
        }
    }
}
