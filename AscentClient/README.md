# AscentClient (Fabric, Minecraft 1.21.4)

## Budowanie: IntelliJ IDEA
1. Zainstaluj JDK 21 i IntelliJ IDEA Community.
2. File > Open i wybierz folder AscentClient. Poczekaj, az Gradle pobierze Minecrafta.
3. Panel Gradle > Tasks > build > build. Plik: build/libs/AscentClient-1.0.0.jar
   (nie bierz tego z koncowka -sources). Test bez instalacji: Tasks > fabric > runClient.

## Budowanie: GitHub, bez instalowania czegokolwiek
Wrzuc cala zawartosc folderu (razem z .github) do repozytorium, otworz Actions > build
i pobierz artefakt AscentClient.

## Instalacja
Fabric Loader dla 1.21.4, a do folderu mods: Fabric API dla 1.21.4 i AscentClient-1.0.0.jar.

## Sterowanie
- Prawy Ctrl: GUI
- Lewy klik na module: wlacz/wylacz; prawy klik: ustawienia
- Bind: kliknij i wcisnij klawisz; Esc, Delete lub prawy klik usuwa bind
- Kolor: kliknij wiersz koloru, zeby rozwinac suwaki

Ustawienia zapisuja sie w config/ascentclient.json.

## Nowosci (v1.1)
- Combat: TriggerBot (atakuje cel pod celownikiem; PPM na module = ustawienia), AutoTotem (wkłada totem do off-handu, licznik na HUD)
- Nowe GUI: gradient, zaokrąglone panele, pigułki zakładek, sparowane suwaki koloru, okno zamykane Esc lub prawym Ctrl
- PPM na module otwiera/zamyka jego ustawienia; PPM na "Bind" usuwa bind

## v1.2
- Movement: AutoSprint, NoFall
- Visuals: Fullbright (Gamma / Night Vision), Hitboxes, Zoom (bind), Watermark
