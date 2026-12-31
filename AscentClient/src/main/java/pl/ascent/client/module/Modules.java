package pl.ascent.client.module;

import java.util.List;

/** Nowy modul: napisz klase, dodaj pole i dopisz do ALL. GUI, bindy i zapis dzialaja same. */
public final class Modules {
    public static final Module NO_JUMP_DELAY = new Module("NoJumpDelay", Category.MOVEMENT);
    public static final AutoSprint AUTO_SPRINT = new AutoSprint();
    public static final NoFall NO_FALL = new NoFall();
    public static final Fullbright FULLBRIGHT = new Fullbright();
    public static final Hitboxes HITBOXES = new Hitboxes();
    public static final Zoom ZOOM = new Zoom();
    public static final Watermark WATERMARK = new Watermark();
    public static final TriggerBot TRIGGER_BOT = new TriggerBot();
    public static final AutoTotem AUTO_TOTEM = new AutoTotem();
    public static final Tracers TRACERS = new Tracers();
    public static final Nametags NAMETAGS = new Nametags();
    public static final ChinaHat CHINA_HAT = new ChinaHat();
    public static final Trails TRAILS = new Trails();
    public static final Particles PARTICLES = new Particles();

    public static final List<Module> ALL =
            List.of(TRIGGER_BOT, AUTO_TOTEM, NO_JUMP_DELAY, AUTO_SPRINT, NO_FALL,
                    TRACERS, NAMETAGS, HITBOXES, FULLBRIGHT, ZOOM, WATERMARK, CHINA_HAT, TRAILS, PARTICLES);

    private Modules() {}
}
