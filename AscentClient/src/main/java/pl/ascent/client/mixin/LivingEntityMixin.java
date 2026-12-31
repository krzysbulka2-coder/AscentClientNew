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

    /** SwingAnimations: podmienia postep zamachu lokalnego gracza. */
    @org.spongepowered.asm.mixin.injection.Inject(method = "getHandSwingProgress", at = @At("RETURN"), cancellable = true)
    private void ascent$swing(float tickDelta, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        float v = pl.ascent.client.module.SwingAnimations.modify(cir.getReturnValueF(), tickDelta);
        cir.setReturnValue(v);
    }

    /** NoPush: nie pozwala innym graczom/entom pchac lokalnego gracza. */
    @org.spongepowered.asm.mixin.injection.Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void ascent$noPush(net.minecraft.entity.Entity entity, CallbackInfo ci) {
        if (pl.ascent.client.module.Modules.NO_PUSH.enabled && (Object) this == MinecraftClient.getInstance().player) ci.cancel();
    }

    /** NoPush (Woda): lokalny gracz nie jest pchany przez plyny. */
    @org.spongepowered.asm.mixin.injection.Inject(method = "isPushedByFluids", at = @At("HEAD"), cancellable = true)
    private void ascent$noWaterPush(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        pl.ascent.client.module.NoPush np = pl.ascent.client.module.Modules.NO_PUSH;
        if (np != null && np.enabled && np.water() && (Object) this == MinecraftClient.getInstance().player) cir.setReturnValue(false);
    }
}
