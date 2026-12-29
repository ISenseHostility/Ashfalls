# Tests

`servertest.py` tests the finished jars the way players use them: on a real server, with the real game joined to it.

```bash
./gradlew collectJars
python3 test/servertest.py --accept-eula
```

`--accept-eula` means that you accept [Minecraft's EULA](https://aka.ms/MinecraftEULA) for the test servers.

A full run covers every folder in `targets/`, and the Forge 1.20.1 jar also on NeoForge. It ends with "Everything passed.",
or with a list of the checks that failed and exit code 1. With 4 cores and 16 GB of memory it takes 60 to 90 minutes.
For a part of it, use for example `--mc 26.4.1 --loader fabric --test storms items`.

| Test | What it checks |
| --- | --- |
| `storms` | What the three storms do to the land, crops, fires, the player and undead, and what rain does afterwards |
| `items` | Every drop and recipe in the jar, the Ash Vane, the Ashen Cloak, Smoked Glass, Potash and grey plants |
| `glow` | The glow of lights in ash fog, by its colour on screen. `glow-fabulous` and `glow-off` repeat it with other settings |
| `looks` | A storm that comes by itself, and photos of everything the mod adds |
| `restart` | The config file, and storms when the server restarts |
| `upgrade` | A world and config from the last release, which it builds from the git history |
| `sodium` | Fog, grey plants and the glow with Sodium, on the versions and loaders it's made for |
| `singleplayer` | A world without a server |

The tests also fail when the mod causes an error in a log. The logs and photos are in `build/servertest/<loader>-<version>`.
Look at the photos after a change to how things look: the checks only measure the colours of the glow and of grey plants.

New blocks and recipes are tested by themselves. Anything else that's new needs a check in `checks.py`.

## What it needs

- Linux, with 5 GB of memory and a processor core for each test that runs at the same time. It runs as many as fit, unless
  you set `--jobs`
- JDK 17, 21 and 25
- `Xvfb`, ImageMagick, and Mesa's software drivers for OpenGL and Vulkan
- `pip install portablemc python-xlib pillow numpy`
