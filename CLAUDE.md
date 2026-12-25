# Deep Debris (Asciiverse packaging)

Abstruse Paradox's falling-cubes survival sandbox (Java, Lanterna, AGPL-3.0), packaged for the
Asciiverse catalog (id and command `deep-debris`, kind `game`, genre `sandbox`).
Not our code: keep our changes small and separate, and list every one in
PATCHES.md.

- `upstream` is gitlab.com/Absthistle/debris (branch `main`); ours is branch
  `asciiverse`, `origin` github.com/theasciiverse/deep-debris.
- **Never push upstream's history or its 66 rawAmbience sounds** (PATCHES.md).
  To update: take upstream's changes as a patch (`git diff e5c2fd61
  upstream/main`), check new sounds and their license, commit.
- Build: `asciiverse/build.sh jar` (JDK 17), then `asciiverse/build.sh stage`
  (JDK 21 or newer); run `stage/deep-debris`.
- Test: `python3 asciiverse/check.py stage/deep-debris` (needs pyte). Upstream's tests:
  `./gradlew test` (JDK 17, two minutes).
- Release: tag `v<date of upstream's source>-av.<n>` and push it.
- Saves and settings: `$XDG_STATE_HOME/deep-debris`. For scripted runs set HOME and
  XDG_STATE_HOME to a scratch folder in the same command, and mute the game with
  an `options.ini` there (`[audio]`, `master volume = 0`).
- Preview: `asciiverse/record-preview.sh stage`. The world comes from a typed
  seed.
- Catalog drafts: `asciiverse/deep-debris.toml` and `.md`, copied to hub.
- The recipe for Java titles is in LeTrain's PATCHES.md.
