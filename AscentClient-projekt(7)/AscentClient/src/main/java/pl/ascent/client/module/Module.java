package pl.ascent.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.ascent.client.render.Frame;
import pl.ascent.client.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;
    /** kod klawisza GLFW, -1 = brak */
    public int key = -1;

    public Module(String name, Category category) { this.name = name; this.category = category; }

    protected <T extends Setting> T add(T setting) { settings.add(setting); return setting; }

    public void toggle() {
        if (!enabled && pl.ascent.client.AscentClient.terminated) return;
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    /** Zwraca true, gdy klawisz zostal obsluzony (np. klawisz modulu dzialajacego na przytrzymanie). */
    public boolean onKey(int key, boolean pressed) { return false; }
    public void onTick() {}
    public void onWorldRender(Frame frame) {}
    public void onHudRender(DrawContext ctx, float delta) {}
}
