package pl.ascent.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.util.Identifier;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.ascent.client.gui.ClickGui;
import pl.ascent.client.module.Module;
import pl.ascent.client.module.Modules;
import pl.ascent.client.render.Draw;
import pl.ascent.client.render.Frame;

public class AscentClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("AscentClient");
    public static final int GUI_KEY = GLFW.GLFW_KEY_RIGHT_CONTROL;

    @Override public void onInitializeClient() {
        Config.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null || client.isPaused()) return;
            for (Module m : Modules.ALL) if (m.enabled) m.onTick();
        });

        WorldRenderEvents.LAST.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;
            Draw.capture(context.projectionMatrix(), context.positionMatrix(), context.camera().getPos());
            Frame frame = new Frame(context.camera(), context.tickCounter().getTickDelta(true));

            // Ustawiamy obrot kamery sami, zeby nie zalezec od stanu po innych modach.
            var stack = RenderSystem.getModelViewStack();
            stack.pushMatrix();
            stack.set(context.positionMatrix());
            try {
                for (Module m : Modules.ALL) if (m.enabled) m.onWorldRender(frame);
            } finally {
                stack.popMatrix();
            }
        });

        HudLayerRegistrationCallback.EVENT.register(layered -> layered.attachLayerBefore(IdentifiedLayer.CHAT,
                Identifier.of("ascentclient", "hud"), (ctx, counter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;
            for (Module m : Modules.ALL) if (m.enabled) m.onHudRender(ctx, counter.getTickDelta(true));
        }));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) Modules.PARTICLES.hit(entity);
            return ActionResult.PASS;
        });
    }

    /** Zwraca true, gdy klawisz zostal obsluzony i gra ma go zignorowac. */
    public static boolean onKeyPress(int key) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.currentScreen != null) return false;
        if (key == GUI_KEY) {
            client.setScreen(new ClickGui());
            return true;
        }
        for (Module m : Modules.ALL) {
            if (m.onKey(key, true)) return true;
            if (key != -1 && m.key == key) m.toggle();
        }
        return false;
    }

    /** Zwolnienie klawisza (moduly na przytrzymanie). */
    public static boolean onKeyRelease(int key) {
        for (Module m : Modules.ALL) if (m.enabled && m.onKey(key, false)) return true;
        return false;
    }
}
