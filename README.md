# No Fog

**No Fog** is a lightweight Minecraft mod that lets you choose which kinds of fog you see. All fog is removed by default.

## Features

* **Crystal Clear Vision:** Removes all fog out of the box to maximize your view.
* **Fog Toggles:** Turn each kind of fog back on separately (see below).
* **Universal Dimension Support:** Operates effectively in the Overworld, the Nether, and the End.
* **Client-Side Execution:** Runs entirely on the client, allowing you to use it on multiplayer servers without server-side installation.

## Fog Toggles

ON means you see the fog, OFF means it is removed. Every toggle starts OFF.

| Toggle | What it covers |
|---|---|
| Render distance fog | The edge of the loaded world, and the fade-in of new chunks |
| Atmosphere fog | Open-air haze in every dimension, plus rain, boss, sky and cloud fog |
| Water fog | The view underwater |
| Lava fog | The view inside lava |
| Powder snow fog | The view inside powder snow |
| Blindness fog | The fog of the Blindness effect |
| Darkness fog | The fog of the Darkness effect (its screen dimming stays) |

To change them, install [Mod Menu](https://modrinth.com/mod/modmenu), open **Mods**, select **No Fog by MrSocks** and click the settings button. Mod Menu is optional: without it, edit `config/nofogbymrsocks.json` while the game is closed (`true` means ON).

> **Playing on servers:** removing water, lava, Blindness or Darkness fog gives an advantage, and some servers ban it. Check the server's rules before joining.

## Installation

1. Install a compatible mod loader (Fabric) on your system, along with Fabric API.
2. Download the latest `.jar` file from the releases page.
3. Place the file into your Minecraft `mods` directory.
4. Launch the game.

## Building from Source

If you want to compile the mod from the source code, follow these steps:

1. Clone the repository:
   ```bash
   git clone https://github.com/MrSocks75/no-fog-by-mrsocks75.git
   ```
2. Build it with Java 25:
   ```bash
   cd no-fog-by-mrsocks75
   ./gradlew build
   ```
3. Find the mod `.jar` in `build/libs`.
