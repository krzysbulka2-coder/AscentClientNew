package pl.ascent.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting {
    public final double min, max, step;
    public double value;

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name);
        this.value = value; this.min = min; this.max = max; this.step = step;
    }

    public float f() { return (float) value; }
    public float fraction() { return (float) ((value - min) / (max - min)); }

    public void set(double v) {
        v = Math.round(v / step) * step;
        value = Math.max(min, Math.min(max, v));
    }

    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement json) { set(json.getAsDouble()); }
}
