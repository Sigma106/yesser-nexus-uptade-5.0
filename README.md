# NEXUS 0.3.0
Fabric client mod for Minecraft Java 1.21.11 (Java 21).

## Build on GitHub
1. Unzip. Create a new GitHub repository.
2. Add file > Upload files: drag in everything inside the folder, then commit.
3. Make sure `.github/workflows/build.yml` is there (hidden folders are often skipped). If not: Add file > Create new file, type that path, paste the file's contents.
4. Open Actions > build. When green, download the `nexus-jar` artifact and unzip it.

Local alternative: install JDK 21 and Gradle 9.2.1, run `gradle build`; the JAR is in `build/libs`.

## Install
Install Fabric Loader for 1.21.11, then put the NEXUS JAR and Fabric API in `.minecraft/mods`.

## Use
- Right Shift: menu. Click toggles, right-click binds a key (Esc clears).
- Scroll on Zoom to set its level; hold C to zoom.
- Pick a category on the left or type to search.
- Settings tab: HUD editor, accent colour, player/mob outline colour, 3 profiles, reset.
- Toggle Sneak needs the vanilla Sneak option set to Hold.
- Edit HUD: drag, scroll to resize, R resets.
- Settings save to `config/nexus-1.json` to `nexus-3.json`.

### Player tab
- Toggle Sprint / Toggle Sneak
- **Player ESP** — outlines other players through terrain. Colour is editable from Settings > Player outline colour.
- **Anti AFK** — taps Sneak every 30s while no screen is open, to keep the session from idling out.
- **Auto Respawn** — presses Respawn automatically, shortly after the death screen appears.

### World tab
- **Mob ESP** — outlines living entities (animals, villagers, monsters) through terrain. Colour is editable from Settings > Mob outline colour.

### Title screen
The vanilla Minecraft logo is replaced with a NEXUS wordmark; everything else (Singleplayer/Multiplayer/Realms/Mods buttons, panorama, version text) is untouched.

Check server rules before using it online (Fullbright, Zoom, and ESP are banned on some).
