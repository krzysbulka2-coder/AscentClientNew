package pl.ascent.client.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), VISUALS("Visuals");

    public final String title;
    Category(String title) { this.title = title; }
}
