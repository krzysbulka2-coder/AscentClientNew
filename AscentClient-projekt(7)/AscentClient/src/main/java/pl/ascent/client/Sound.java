package pl.ascent.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

/** Krotkie dzwieki wlaczania/wylaczania modulu. */
public final class Sound {
    private Sound() {}
    public static void play(boolean on) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getSoundManager() == null) return;
        mc.getSoundManager().play(PositionedSoundInstance.master(on ? SoundEvents.UI_BUTTON_CLICK.value() : SoundEvents.UI_BUTTON_CLICK.value(), on ? 1.6f : 0.9f));
    }
}
