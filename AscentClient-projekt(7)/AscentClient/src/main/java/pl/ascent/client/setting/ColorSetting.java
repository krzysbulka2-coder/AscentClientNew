package pl.ascent.client.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.awt.Color;

public class ColorSetting extends Setting {
    /** odcien, nasycenie, jasnosc, przezroczystosc (kazde 0..1) */
    public final float[] hsba = new float[4];
    public boolean rainbow;
    /** czy paleta jest rozwinieta w GUI */
    public boolean open;

    public ColorSetting(String name, int argb) {
        super(name);
        Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, hsba);
        hsba[3] = (argb >>> 24) / 255f;
    }

    public int argb() { return argb(0f); }

    /** shift przesuwa odcien w trybie Rainbow (do gradientow) */
    public int argb(float shift) {
        float hue = rainbow ? (System.currentTimeMillis() % 4000L) / 4000f + shift : hsba[0];
        int alpha = Math.round(hsba[3] * 255);
        return alpha << 24 | Color.HSBtoRGB(hue, hsba[1], hsba[2]) & 0xFFFFFF;
    }

    public static int fade(int argb, float mul) {
        int a = Math.round((argb >>> 24) * Math.max(0f, Math.min(1f, mul)));
        return a << 24 | argb & 0xFFFFFF;
    }

    @Override public JsonElement save() {
        JsonArray a = new JsonArray();
        for (float v : hsba) a.add(v);
        a.add(rainbow);
        return a;
    }
    @Override public void load(JsonElement json) {
        JsonArray a = json.getAsJsonArray();
        for (int i = 0; i < 4; i++) hsba[i] = Math.max(0f, Math.min(1f, a.get(i).getAsFloat()));
        rainbow = a.get(4).getAsBoolean();
    }
}
