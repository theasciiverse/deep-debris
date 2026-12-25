# What is inside

Deep Debris is under the GNU Affero General Public License, version 3 (`LICENSE`).
Its source, with our changes (`PATCHES.md`), is at
https://github.com/theasciiverse/deep-debris. `lib/deep-debris.jar` also holds these
libraries, unchanged; their licenses are in `licenses`:

| Library | License | Source |
|---|---|---|
| Lanterna 3.2.0-alpha1 | LGPL-3.0 | https://github.com/mabe02/lanterna |
| fastutil 8.5.16 (the classes the game uses) | Apache-2.0 | https://github.com/vigna/fastutil |
| Log4j 2.20.0 | Apache-2.0 | https://github.com/apache/logging-log4j2 |
| Gson 2.13.1 | Apache-2.0 | https://github.com/google/gson |
| ini4j 0.5.4 | Apache-2.0 | https://ini4j.sourceforge.net |
| JOrbis and JOgg 0.0.17 | LGPL-2.0 or later | https://github.com/ymnk/jorbis |
| Commons RNG 1.5 | Apache-2.0 | https://github.com/apache/commons-rng |

Each class sits in the jar as an ordinary file, so a library can be replaced by
another version.

The sounds of cubes and abilities come from Pixabay and are under the Pixabay
Content License (`licenses`): part of this game, not to be passed on by
themselves. `player_destroy` is CC0, and so are the ten sounds of menus and
alarms, made for this package (`asciiverse/sounds.py`).

`lib/runtime` is a small Java runtime made with `jlink` from an OpenJDK 25
build (GPL-2.0 with the Classpath Exception; the texts are in
`lib/runtime/legal`): Amazon Corretto on Linux and macOS, source at
https://github.com/corretto/corretto-25, and the Microsoft Build of OpenJDK on
Windows, source at https://github.com/microsoft/openjdk-jdk25u.
