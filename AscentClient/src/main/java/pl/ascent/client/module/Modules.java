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
    public static final KillAura KILL_AURA = new KillAura();
    public static final TriggerBot TRIGGER_BOT = new TriggerBot();
    public static final AutoTotem LEGIT_AUTO_TOTEM = new AutoTotem("LEGIT Auto Totem", true);
    public static final AutoTotem AUTO_TOTEM = new AutoTotem("Auto Totem", false);
    public static final Capes CAPES = new Capes();
    public static final Tracers TRACERS = new Tracers();
    public static final Nametags NAMETAGS = new Nametags();
    public static final ChinaHat CHINA_HAT = new ChinaHat();
    public static final Trails TRAILS = new Trails();
    public static final Particles PARTICLES = new Particles();
    public static final SelfDestruct SELF_DESTRUCT = new SelfDestruct();
    public static final ClickAimAssist CLICK_AIM_ASSIST = new ClickAimAssist();
    public static final AutoArmor AUTO_ARMOR = new AutoArmor();
    public static final AutoCrystal AUTO_CRYSTAL = new AutoCrystal();
    public static final AimAssist AIM_ASSIST = new AimAssist();
    public static final Velocity VELOCITY = new Velocity();
    public static final Reach REACH = new Reach();
    public static final WTap WTAP = new WTap();
    public static final JumpReset JUMP_RESET = new JumpReset();
    public static final AutoClicker AUTO_CLICKER = new AutoClicker();
    public static final AntiMisclick ANTI_MISCLICK = new AntiMisclick();
    public static final ShieldBreaker SHIELD_BREAKER = new ShieldBreaker();
    public static final ElytraSwap ELYTRA_SWAP = new ElytraSwap();
    public static final TotemRefill TOTEM_REFILL = new TotemRefill();
    public static final WindHop WIND_HOP = new WindHop();
    public static final DoubleTap DOUBLE_TAP = new DoubleTap();
    public static final MaceAura MACE_AURA = new MaceAura();
    public static final MaceSwap MACE_SWAP = new MaceSwap();
    public static final AutoDoubleHand AUTO_DOUBLE_HAND = new AutoDoubleHand();
    public static final AutoPearlCatch AUTO_PEARL_CATCH = new AutoPearlCatch();
    public static final AutoStunSlam AUTO_STUN_SLAM = new AutoStunSlam();
    public static final Misplace MISPLACE = new Misplace();
    public static final AirAnchor AIR_ANCHOR = new AirAnchor();
    public static final AnchorMacro ANCHOR_MACRO = new AnchorMacro();
    public static final CrystalOptimizer CRYSTAL_OPTIMIZER = new CrystalOptimizer();

    public static final NoPush NO_PUSH = new NoPush();
    public static final AirStuck AIR_STUCK = new AirStuck();
    public static final AutoFishing AUTO_FISHING = new AutoFishing();
    public static final Ambience AMBIENCE = new Ambience();
    public static final SwingAnimations SWING_ANIMATIONS = new SwingAnimations();
    public static final Esp2D ESP_2D = new Esp2D();
    public static final TargetEsp TARGET_ESP = new TargetEsp();
    public static final TargetHud TARGET_HUD = new TargetHud();
    public static final BindsHud BINDS_HUD = new BindsHud();
    public static final List<Module> ALL =
            List.of(KILL_AURA, TRIGGER_BOT, LEGIT_AUTO_TOTEM, AUTO_TOTEM, AUTO_ARMOR, AUTO_CRYSTAL, AUTO_CLICKER, CLICK_AIM_ASSIST, AIM_ASSIST, SHIELD_BREAKER, ANTI_MISCLICK, JUMP_RESET, ELYTRA_SWAP, TOTEM_REFILL, VELOCITY, REACH, WTAP, WIND_HOP, DOUBLE_TAP, MACE_AURA, MACE_SWAP, AUTO_DOUBLE_HAND, AUTO_PEARL_CATCH, AUTO_STUN_SLAM, MISPLACE, AIR_ANCHOR, ANCHOR_MACRO, CRYSTAL_OPTIMIZER,
                    NO_JUMP_DELAY, AUTO_SPRINT, NO_FALL, HITBOXES, TRACERS, NAMETAGS, FULLBRIGHT, ZOOM, WATERMARK, CHINA_HAT, CAPES, TRAILS, PARTICLES, NO_PUSH, AIR_STUCK, AUTO_FISHING, AMBIENCE, SWING_ANIMATIONS, ESP_2D, TARGET_ESP, TARGET_HUD, BINDS_HUD, SELF_DESTRUCT);

    private Modules() {}
}
