package pl.ascent.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
    public final String[] modes;
    public int index;

    public ModeSetting(String name, String... modes) { super(name); this.modes = modes; }

    public String get() { return modes[index]; }
    public void cycle(int by) { index = Math.floorMod(index + by, modes.length); }

    @Override public JsonElement save() { return new JsonPrimitive(get()); }
    @Override public void load(JsonElement json) {
        for (int i = 0; i < modes.length; i++) if (modes[i].equals(json.getAsString())) index = i;
    }
}
