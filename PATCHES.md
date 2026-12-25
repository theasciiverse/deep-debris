# Changes for the Asciiverse catalog

Deep Debris by Abstruse Paradox, https://gitlab.com/Absthistle/debris, branch
`main` as of December 8, 2026 (commit e5c2fd61, `main.a1890`; upstream has no
other versions). Upstream's history is not here: it holds sounds whose license
does not allow passing them on. The first commit is upstream's source without
its sounds.

- **Sounds**: 66 of upstream's 213 come from rawAmbience and may not be
  redistributed. Left out, with their license text. In their place:
  - ten short ones for the menus and alarms, made by `asciiverse/sounds.py`
    (new, CC0);
  - cubes without a background sound of their own borrow the one of a related
    cube (the list is in `SoundFiles.java`); a few stay silent;
  - a missing sound for the arrival of a cube falls back on the one of its kind,
    as upstream does for cubes without one.
- The other 147 are Ogg Vorbis (quality 4) instead of WAV, 13 MB instead of
  about 200. `SoundFiles.java` (new) finds and decodes them, with JOrbis
  (`AssetManager.java`, `build.gradle`, `module-info.java`).
- **Always in the terminal** (`Game.java`, `LauncherTerminal.java`, new): on
  Windows upstream opens a window. There `deep-debris.exe`
  (`asciiverse/deep-debris.c`) holds the console and passes keys and window
  sizes to the game.
- **A new window size** no longer moves the whole picture up a row now and then
  (`SteadyTerminal.java`, new, `Game.java`): the game drew while Lanterna had the
  cursor in the far corner to measure the window.
- **Shift attacks** by default, with the arrow keys (`GameSettings.java`): many
  terminals don't pass on Ctrl with an arrow key. Alt with a number still works;
  the tutorial says both (`locale_en.properties`).
- Three symbols take two columns in a terminal and pushed the rest of the row
  aside: acid, the ordeal's terrain and the fast-forward sign have others
  (`Acid.java`, `OrdealTerrain.java`, `WorldScreen.java`). The ordeal's
  circuitry was drawn with the Bismillah, which most fonts make many columns
  wide and which doesn't belong on something to destroy; it has another too
  (`OrdealCircuitry.java`). Mould had a private character that only upstream's
  own font knows (`Mould.java`).
- About shows the address, and the statistics go to a file in `screenshots`,
  instead of to the clipboard, which needs a desktop. The setting for the
  window's text size is gone (`StartScreen.java`, `WorldStatsScreen.java`,
  `AccessibilityConfigScreen.java`).
- **Files**: `VERSION` is read from the jar (`World.java`). The launcher starts
  the game in `$XDG_STATE_HOME/deep-debris` (Windows:
  `%LOCALAPPDATA%\deep-debris`), so saves, settings and the log are there.
- **Log**: errors only, in `debris.log`, and nothing on the screen;
  `LOG_LEVEL=info` or `debug` for more (`Main.java`, `log4j2.properties`,
  `DebugSettings.java`). A crash gives the terminal back and says where the log
  is.
- **Processor time**: the game loop and the sound thread slept 100 ns and 1 ns
  at a time and kept two cores busy (`Game.java`, `AudioManager.java`).
- **Crashes**: Enter in an empty list of falls, a hot key in the build menu
  while a search finds nothing, Up in an empty list of saves, and a save with a
  short preview (`FallScreen.java`, `CraftScreen.java`, `MenuScreen.java`,
  `WorldSelectScreen.java`).
- `License/` is now `licenses/`: on Windows and macOS its name is the same as that
  of the file `LICENSE`, and a checkout there lost the file.
- `build.gradle`: a fixed version instead of a count of commits; `VERSION` goes
  in the jar.
- `asciiverse/build.sh` (new): one jar with the libraries for every platform
  (of fastutil only the classes the game reaches, without JNA and the fonts),
  and per platform a folder with the launcher, the jar and a small Java runtime.
- `asciiverse/deep-debris.sh` (new): the launcher.
- **A package without Java**, `deep-debris-java.tar.gz` (`asciiverse/build.sh
  small`, `asciiverse/deep-debris-java.sh`, new): for Linux and macOS with a
  Java 17 or newer.
- `asciiverse/THIRD-PARTY.md`, `licenses/LICENSE (JOrbis)` (new),
  `LICENSE_OTHER`: what else is inside.
- `.github/workflows/asciiverse-release.yml` (new): builds the jar once, runs
  upstream's tests, and builds the archives for Linux (glibc), macOS and
  Windows, x86-64 and ARM64, plays each of them for a short while, and adds
  SHA256SUMS, on a `*-av.*` tag. Java comes from Amazon Corretto 25, and for
  Windows from Microsoft's build.
- `.github/workflows/asciiverse-smoke.yml`, `asciiverse/smoke-local.py` (new):
  hub's smoke test against this repo's own release.
- `.github/workflows/asciiverse-java.yml` (new): tests the package without Java.
- `asciiverse/check.py`, `asciiverse/play.py` (new): plays the game for a short
  while in a pseudo-terminal.
- `asciiverse/record-preview.sh`, `asciiverse/drive.py` (new): the preview.
- `asciiverse/deep-debris.toml`, `.md`, `.cast` (new): the catalog manifest,
  store page and preview.
- `CLAUDE.md`, `PATCHES.md`, `UPSTREAM.md` (new): notes.
