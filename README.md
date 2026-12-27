# Player ESP (Fabric 1.21.11)

Outlines nearby players through walls, including crouching and invisible ones.

- **H** turns it on or off
- **O** opens the settings: style (glow, box or both), range, box thickness, and a switch and colour for each of standing, crouching and invisible

Both keys can be changed in Options > Controls. Settings are saved in `config/playeresp.json`.
Needs Fabric Loader and Fabric API.

## Build

GitHub: push this folder to a repository, open the Actions tab, and download `player-esp` from the finished run.

On your computer (Java 25): run `./gradlew build` (`gradlew.bat build` on Windows). The jar appears in `build/libs`.

Only use it in singleplayer or on servers that allow it.
