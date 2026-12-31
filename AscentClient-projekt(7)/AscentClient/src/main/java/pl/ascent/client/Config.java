package pl.ascent.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import pl.ascent.client.module.Module;
import pl.ascent.client.module.Modules;
import pl.ascent.client.setting.Setting;

import java.nio.file.Files;
import java.nio.file.Path;

/** Zapis do .minecraft/config/ascentclient.json */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("ascentclient.json");

    /** Sciezka pliku konfiguracji (uzywana tez przez SelfDestruct). */
    public static java.nio.file.Path file() { return FILE; }

    private Config() {}

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject(), settings = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            for (Setting s : m.settings) settings.add(s.name, s.save());
            o.add("settings", settings);
            root.add(m.name, o);
        }
        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (Exception e) {
            AscentClient.LOG.error("Nie zapisano ustawien", e);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : Modules.ALL) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                String name = m.name;
                m.enabled = o.get("enabled").getAsBoolean();
                if ("SelfDestruct".equals(name)) m.enabled = false; // nigdy nie przywracaj "panic button" po restarcie
                m.key = o.get("key").getAsInt();
                JsonObject settings = o.getAsJsonObject("settings");
                for (Setting s : m.settings) if (settings.has(s.name)) s.load(settings.get(s.name));
            }
        } catch (Exception e) {
            AscentClient.LOG.error("Nie wczytano ustawien", e);
        }
    }
}
