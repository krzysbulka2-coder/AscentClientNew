package pl.ascent.client.mixin;

import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Dostep do ochronnej metody pushEntities w PlayerEntity. */
@Mixin(net.minecraft.entity.player.PlayerEntity.class)
public interface IPlayerEntity {
    @Invoker("pushEntities")
    static void ascent$pushEntities(net.minecraft.entity.player.PlayerEntity self) {
        throw new AssertionError();
    }
}
