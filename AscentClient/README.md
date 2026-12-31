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


## v1.3
- AutoTotem: naprawiony (sloty PlayerScreenHandler, SWAP na offhand 40). Dwa warianty:
  "LEGIT Auto Totem" (otwiera ekwipunek, klika i zamyka) oraz "Auto Totem" (bez otwierania ekwipunku).
- Capes: pelerynka z 6 motywów kolorystycznych + tęcza i własny kolor.
- Particles: tryby kolorów (Jeden / Tęcza / Losowy).
- ClickGui: nowy wygląd, kolumny bez nakładania, przewijana lista i panel, pasek przewijania.

## v1.4
- SelfDestruct (Visuals): po wlaczeniu klient sie wylacza do konca sesji (GUI, bindy, moduly).
  Tryb "Ukryj klienta" - wraca po restarcie gry; "Usun plik moda" - kasuje AscentClient-<wersja>.jar z mods
  i config/ascentclient.json (znika na stale).
- ClickGui: poprawione wspolrzedne przycinania (enableScissor liczony w pikselach ekranu), lista modulow i ustawienia widoczne.


## v1.5 - uruchamianie bez bledu "Unknown command-line option '-b'"
Ten blad oznacza, ze IntelliJ probowal odpalic plik build.gradle z linii polecen (Run) zamiast
zadania Gradle. Poprawnie:
1. W panelu Gradle (sloń) kliknij ikone odswiezania.
2. Rozwin AscentClient > Tasks > build i KLIKNIJ DWUKROTNIE "build".
3. Nie klikaj prawym > Run na build.gradle - to wlasnie powoduje "-b".


## v1.6 (1.21.4)
- NoPush, AirStuck, AutoFishing, Ambience (kolor nieba), SwingAnimations (wybor animacji)
- 2DESP, TargetESP (Kryształ/Kula/Krąg), TargetHUD, BindsHUD
- HUD: watermark, panel celu, notyfikacje + dzwiek przy wlaczeniu/wylaczeniu, lista bindow


## v1.7 (1.21.4)
- Ambience dziala: mixin ClientWorld.getSkyColor podmienia kolor nieba (motywy + tecza + wlasny kolor)
- SwingAnimations dziala: mixin LivingEntity.getHandSwingProgress zmienia postep zamachu
- TargetESP: cel ustawiany przez KillAure; KillingAura dodaje do listy celow
- NoPush: LivingEntityMixin.cancel na pushAwayFrom dla lokalnego gracza
