# NovaGlass — Minecraft 1.21.11

Fabric client mod for **Minecraft 1.21.11**.

## Download the mod

1. Open **Actions** → **Build NovaGlass**.
2. Open the latest successful run.
3. Download the artifact **NovaGlass-v16-Minecraft-1.21.11**.
4. Extract the downloaded ZIP; the installable mod JAR is inside.

Every push to `main` starts a build automatically. The workflow uses Java 21 and Gradle 9.2.1.

## Performance profile

The lightweight profile is enabled by default. It leaves Minecraft's own graphics settings, mouse sensitivity, key bindings, fullscreen mode, render distance, VSync and FPS limit untouched.

It temporarily suppresses expensive optional NovaGlass effects (extra particles, custom name-tag raycasts, HUD shadows, hitboxes and animated overlays). Turn it on or off from the menu's **FPS profile** control, or use:

- `/nova perf` — toggle the profile.
- `/nova perf on` — enable it.
- `/nova perf off` — disable it.
- `/nova status` — show FPS, FPS cap, render/simulation distance, VSync and profile state.

Modules selected in the menu remain selected; the performance profile only suspends the heavier ones until it is turned off.

## Commands

- `/nova` — toggle NovaGlass HUD/effects.
- `/nova help` — show command help.
- `/nova note <text>` — show a note on screen.
- `/nova timer <seconds>` — timer from 1 to 86400 seconds.
- `/nova alarm HH:mm` — local-time alarm.
- `/nova calc <expression>` — basic arithmetic, e.g. `/nova calc 64*27`.
- `/nova snake` — open the Snake mini-game.
- `/nova random` — choose a random theme.
- `/kfg 1`, `/kfg 2`, `/kfg 3` — load a configuration slot.
- `/kfg save 1`, `/kfg save 2`, `/kfg save 3` — save a configuration slot.

## Compatibility

- Minecraft: 1.21.11
- Fabric Loader, Fabric API and Yarn versions: `gradle.properties`
- Java: 21
