package pl.ascent.client.module;

import net.fabricmc.loader.api.FabricLoader;
import pl.ascent.client.AscentClient;
import pl.ascent.client.Config;
import pl.ascent.client.setting.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * "Panic button": po wlaczeniu klient przestaje dzialac.
 * - HIDE: chowa sie do konca sesji (GUI, bindy i moduly przestaja dzialac; po restarcie gry wraca),
 * - DELETE: dodatkowo kasuje swoj plik .jar z mods/ oraz config/ascentclient.json (znika na stale).
 */
public class SelfDestruct extends Module {
    private final ModeSetting mode = add(new ModeSetting("Tryb", "Ukryj klienta", "Usuń plik moda"));
    private final BoolSetting closeGui = add(new BoolSetting("Zamknij GUI", true));

    public SelfDestruct() { super("SelfDestruct", Category.SELF_DESTRUCT); }

    @Override public void onDisable() { AscentClient.terminated = false; }

    @Override public void onTick() {
        if (AscentClient.terminated) return;
        AscentClient.terminated = true; // od tego momentu nic nie rysuje i nie reaguje na klawisze
        if (closeGui.value && mc.currentScreen != null) mc.setScreen(null);
        if (mode.index == 1) deleteFiles();
        enabled = false;
        pl.ascent.client.Config.save();
    }

    private static void deleteFiles() {
        try {
            Path jar = FabricLoader.getInstance().getModContainer("ascentclient")
                    .flatMap(container -> container.getOrigin().getPaths().stream().findFirst()).orElse(null);
            if (jar != null) Files.deleteIfExists(jar);
        } catch (Exception e) {
            AscentClient.LOG.error("Nie usunieto pliku moda", e);
        }
        try {
            Files.deleteIfExists(Config.file());
        } catch (Exception e) {
            AscentClient.LOG.error("Nie usunieto configu", e);
        }
    }
}
