# About

Deep Debris is a real-time miniature sandbox survival game designed in Java, using the Lanterna terminal library to render the 3D game in 2D slices. The project opens into a flat foundation of stone, which is gradually showered with random cubes/entities/objects. The player must navigate through, manipulate, and destroy these cubes to gather resources, craft cubes of their own, and ensure their health remains stable. *Or they can just enjoy the soundscape...*

![Window capture of the early game](readme_assets/DebrisStart.png)

## Building/Starting the Game

To launch the game, the system must meet multiple requirements, including Java (preferrably 17), and if running in terminal, a monospace font that supports a wide variety of UTF-8 characters (JuliaMono recommended). Furthermore, if the game is launched in a terminal (Windows OS not supported), it will run in that terminal.

### Simple Build (No JRE)

If building from source, as opposed to launching from a pre-built binary (such as from Itch), the build task only requires running `./gradlew build` (or `gradlew.bat build` on Windows) within the project directory. Be sure Java 17 is the active Java version.

After building the project, extract the .zip file under `./build/distributions/` into a directory of your choice, and launch either the .bat (Windows) or the unextended bash (Linux) file according to your operating system. If the game does *not* launch, ensure your Java version and Java paths are correct; otherwise review and possibly upload the `debris.log` file if a solution cannot be inferred.

### Full Build (With JRE)

Building for proper distribution requires installing JDK 17 for Windows and Linux distributions, such as from https://adoptium.net/temurin/releases?version=17 . The compressed files should be placed in `./packr/jdk` and named `temurin-17-linux-x64.tar.gz` and `temurin-17-windows-x64.zip` for Linux and Windows respectively. To compile and append the custom JRE, perform the `./gradlew packrAll` (Linux) or `./gradlew.bat packrAll` (Windows) command in the main directory.

Upon concluding the build, directories for both Linux and Windows should be under `./build/install`.

## Controls

Deep Debris is solely accessible through keyboard. Prioritize learning the basic controls, then later all the special infobox/view mode functions to reduce tedium.

**TERMINAL NOTICE: `CTRL` or/and `ALT` input - necessary for attack - may not function in some terminals. As a workaround, SHIFT TO ATTACK can be enabled in settings.**

### Basic (READ)

- All basic functions are covered in the in-game tutorial. Check it out!
- Movement is currently performed through numeral keys, and `,`/`.` for vertical movement.
- Attacking cubes occurs while `CTRL`/`ALT` and a movement key are held. For every second of attacking, the player deals 1 damage to the last cube of the targeted tile. In addition, the player may attack the first cube of the tile they are within, using `CTRL+5`.
- Look mode (`l`) pauses the game and disconnects the camera from the player. They may freely move between layers and examine all the cubes currently present in the world. To exit look mode, press `Escape` or the same key used to enter it.
- The player may observe their full status description through the infobox using `p`, or `SHIFT+p` for an extended view.
- `SPACE` toggles game pause state. Look mode will do this inherently.
- `i` opens the cube and ability reference library. Search with `/` and `ENTER`, or use `TAB` to toggle the cube/ability listing.
- `e` opens the build menu. `TAB` will transition the category from UNLOCKED>LOCKED>ALL, while ENTER will either unlock or begin placing the selected cube. Press `ESC` to cease building.
- `ESC` under normal circumstances (not in any special mode) will access a screen allowing the player to edit configurations or close the session.
- `?` will show all available keybinds under the current menu.

### Infobox and view modes

The infobox (right rectangle which consumes most of the window) displays the current attributes of the currently-viewed cube, as well as the next cube to enter the world. To update the cube in view, either attack a new cube, or hover the (`l`)ook mode cursor over it. The box displays the following information, on the respective lines:

1. Tile, Name, Health. Viewing index, density.
   1. The graphic of the displayed cube. This is faded if its layer is not aligned with the one in view.
   2. Name of the cube. Self-explanatory.
   3. The cube's health, and maximum health. If either becomes 0, it dies (will still remain in box until another is selected).
   4. The index of the cube in view. Only applies if multiple cubes occupy the tile, and index isn't 0.
   5. The quantity of cubes sharing the tile.
2. Resources, Factions.
   1. Resources (aka fragments) available in this cube. Cubes with Gathering may harvest each individual fragment at a 50% rate.
   2. Factions of the cube. Some abilities exhibit special behaviour if they share a faction, such as nullified damage.
3. Abilities. Every further line except the last describes only abilities, either in simplified or descriptive mode, whichever is set.
4. Falling cube, wisdom, player fragments
   1. The next cube which will appear in the world, via the natural skycube process. The various colours beyond it represent the next categories in queue.
   2. How many cubes have fallen into the world thusfar - may be allocated into replicating cubes for crafting.
   3. All fragments the player owns (resource,struct,life,energy,mind,chaos). The player cube may destroy cubes to increment these values.

In extended view (`SHIFT+P`), players may remove certain undesirable abilities, by navigating them with `TAB` and `DELETE`.

`[`/`]` - Scroll the ability list.

`{`/`}` - Alternate between cubes in the same tile.

`SHIFT+l` - Lock or unlock the current cube in the infobox

`ENTER` - Expand a cube's description to the full size of the window.

<br>

View modes may be utilized in the event multiple cubes occupy the same tile (such tiles would be coloured yellow). 
These allow for quick observation without needing to examine every such tile with `l`.

`v` - Display most recent to enter tile (default).

`b` - Display rarest.

`n` - Displays highest category (Token>Terrain>Feature>Volatile>Crafted).

`SHIFT+MODE` - Enter view mode with reverse priority.

`@` - Toggle player/camera-cube priority (displayed over everything else in sort order by default).

### Additional

#### Cube/Layer View (Look Mode)

`r` - View the lowest generated stone layer of the world.

`SHIFT+r` View the actual lowest layer (cubes in the void).

`t` - View layer 1.

`SHIFT+t` - View the highest layer of the world.

`u` - Set look cursor to where the next skycube will spawn.

`SHIFT+u` - Set cursor to where the last skycube spawned.

`y` - View the cube to last hit the player.

`SHIFT+i` - Set look cursor to the infocube.

#### Auxiliary

`/` - Enter the search UI and engage typing prompt. `ENTER` to complete the filter. When finished, press `ENTER` again to engage search mode beginning with the selected cube. Navigate through cubes in the filter using `;` and `'`. Many screens also have their own search functionality which can be engaged with this key.

`w` - Set infobox cube to the World Cube. `SHIFT+W` opens its attributes in an extended screen.

`c` - Sets the camera to the player. `SHIFT-C` transfers the POV to the cube in infobox.

`f` - Open the fallen cubes UI, displaying up to the last thousand fallen cubes, including the current pending fall.

`d` - Toggle depth view, to display the cube above instead of below, or vice versa; this also causes depth numbers to trace up instead of down.

`5` - Advance a tick while in look mode.

`N`/`E`/`C` - In library or crafting, toggle display for natural, entropy, and construct factions, respectively.

`$` - In crafting, toggle to display only affordable cubes. Under the `REPLICATE` tab, this refers to a cube's wisdom cost; otherwise, this is determined by their fragment cost.

`g`/`h`/`j`/`k` - Enter buildmode with the selected hotbar slot. Hotbar can be defined by entering the craftscreen and using the respective keys while the cursor is over the selected cube.

`DELETE` - While in any sandbox mode, exile the current cube in the infobox. If building, this will instead erase the last cube under the cursor position. 

`\` - Toggle whether player-spawned cubes will inherit their natural faction (sandbox only).

`SHIFT+ESC` - Open session menu directly, without disengaging certain systems like look mode.

`S` - Open World Stats menu. This reveals the uniques present in the spawning pool, as well as many auxiliary world stats such as the dominant factions in a world.

`d` - Show simplified abilities in Cubescreens.

`D` - In cube search screen, toggle the cube description.

#### Fun

`~` - Take a text screenshot. It will be sent to the screenshots directory under the game's main folder.

`s` - In any cube menu, play the sound of the selected cube, if it has one.

## Mechanics

### Map Display

The map represents all cubes and occurring events in the game. Tiles are represented by various text characters, and their properties by various colours.

Tile characters are coloured accordingly:

1. Category
2. - Blue Player
   - Green Tokens
   - White Terrain
   - Cyan Features
   - Magenta Volatiles
   - Blue CraftOnly
   - Red Uniques
3. Opacity. Non-opaque cubes are slightly faded to indicate move-ability.
4. Layer. Cubes viewed in other layers are heavily faded.

Tile background is coloured accordingly, in order of priority:

1. Selected tile in look mode is red.
2. Next cube to fall highlights its position bright red.
3. Tiles with multiple cubes are yellowed.
4. If cube is not within viewed layer, becomes faded or grey. Applies fade to cube density colour if relevant.
5. Black (default); Nothing there!

### Extra Display 

1. Health. This is almost always the health of the player cube, but may be the camera cube if the player is dead.
2. Viewed Layer, current view mode, depth view (up or down), and camera/player view priority settings.
3. Warnings and hardcore mode status. Warnings disappear if they are resolved.
   - `WA`: The World Cube gained or lost an ability. Resolve by examining the World Cube.
   - `PA`: The player gained or lost an ability. Resolve by examining the player.
   - `ζ`: The player is dead. Resolve by resurrecting the player.

### Cube Abilities

Abilities refer to the properties of a cube, which are massively diverse, with a variety of triggers and very open, complex effects. They are displayed within the infobox, if any are present on the cube currently in view. Sometimes, these abilities can even be considered unique, indicated by their name being coloured bright cyan; such will be acknowledged and respected by certain abilities which perform actions such as duplication. Anyone familiar with most common cubes and abilities currently within the game should make use of the simplified list mode, which dramatically increases the amount which can be displayed within the infobox (the library will still write abilities as normal).

For clarity, important terms to recognize would include:

- `Caster` : The ability holder.
- `Culprit` : The cube which caused this ability to trigger.
- `Tile` : Tiles are world positions, which may or may not contain cubes.
- `X/X Ticks` : First parameter is the current state of the timer; the latter represents when the ability will trigger.
- `X/X Charge` : First parameter is the required Charge; the latter represents the maximum Charge the cube can hold.  
- `Movable` : If a tile contains only non-opaque cubes, or is empty. Tiles containing 50 or more cubes are also considered immovable.
- `Exile` : The target cube dies without triggering further events.
- `Silent/Sneak` : This action will not trigger any events.
- `Placed` : Cube created from player building.
- `Skyfalls/Skyfallen` : Cube created from skycube process.
- `First/Last Cube` : This generally refers to the first/last cube to enter a tile, but more specifically represents the first/last index. If multiple cubes occupy a tile, `SHIFT+v` or entering look mode and scrolling once with `{` will reveal the lower-index cubes.
- `Extra Hp` : The cube receives maximum health and heals by the given value.
- `player/Player` : Player, capitalized, refers to a Player cube (there can technically be more than one). Otherwise, this references the singular official player cube of the game. Fortunately, this discernment will *rarely* come into play.
- `Baseweight` : Individual cubes have varied spawn weights. This refers to their chance to spawn within their category's pool at the start of the game, before it's modified.
- `Forcibly move` : The ability ignores opaque status when determining movement. It is not silent, however, so its movement may still be affected.

Also note that some sections of descriptions are shortened for ease of space; currently, these would include: 

- `(S)` `Stacking` : If an ability of the same id is already present when added, do not append a new ability, but instead increment its stacking value to the former.
- `(W)` `Wirable` : This ability marks the cube as wirable, allowing it to receive Charge from certain abilities.

#### Purging Abilities

By accessing the extended abilities UI for the player (default `SHIFT+p`, or pressing `ENTER` while examining in look mode), it's possible to navigate through each individual ability of the player using `TAB` and `SHIFT+TAB`. An indicator will appear at the bottom of the screen if the currently-selected ability can be purged, and to do so with the `DELETE` key. However, some abilities - most notably debuffs and the initial starting set - cannot be eliminated in this way; said abilities are also faded out in the library abilities tab.

### Cube Data

Some cubes may have a special 'data' property. These do nothing on their own, but are referenced and modified by some abilities. Charge, for example, is a fundamental unit for power-based systems.

### Falling Cubes

Spawned cubes are of four categories: Terrain, Feature, Volatile, and Unique, each with their own frequency of occurring, depending on game stage. Additionally, some cubes can only be produced manually or from other cubes, such as Token and Craft-only types. The player receives a unique category for identification.

### Threats

While Terrain cubes will typically exhibit defencive effects at best, Features can often affect other cubes around them, while Volatiles/Uniques can impact the dynamic of a game entirely. Cubes are coloured by their strength category, white being Terrain, cyan being Features, and magenta representing Volatiles. While Terrain can almost always be ignored or safely gathered for resources, Features can produce a cumulative threat, while Volatiles and Uniques will often require immediate recognition. Nevertheless, most cubes don't actively seek the player in particular, and are oftentimes even beneficial (including Volatiles); the demise of many is complacency.

### Fragments

Cubes destroyed manually, through the player's default melee ability, will provide fragments, each at a 50% rate of what the originally cost. These fragments include, in order:

- `Resource` : The primary fragment type, almost always equal to or greater than the sum of the others. Any mentions of 'resources' refer to this specifically.
- `Struct` : Measure of how significantly a cube impacts nearby tiles, through local effects or sheer stopping power.
- `Life` : Tendency for a cube to replicate or produce other cubes.
- `Energy` : Representation of a cube's ability to move or produce noteworthy effects.
- `Mind` : Measure of how significantly a cube impacts distant tiles.
- `Chaos` : How significantly a cube impacts the base dynamic of the game.

### Crafting

Cubes falling into the world through the skycube process will generate one wisdom immediately before they are spawned into the world. This wisdom can be allocated within the build menu (`e`>`TAB`) to cubes the player wishes to place freely.

Within the build menu, the player may unlock cubes to place into the world, at a cost of wisdom; the cubes available to place are either CRAFTONLY or those which have already appeared in the world; it must be noted that unlocking cubes of greater categories becomes increasingly more expensive, with VOLATILE and CRAFTONLY being the greatest expense. Uniques and Tokens are not normally craftable in survival.

### Factions

Factions determine the alliance of a cube, and can affect how certain abilities interact with other cubes with a similar faction; a cube may possess multiple factions, and typically at least one. They are generally denoted numerically, otherwise alphabetically if among the core factions: 0 (P)layer, 1 (N)atural, 2 (E)ntropy, and 3 (C)onstruct. However, cubes built by the player, using the placement tool, will not inherit any faction. In addition, cubes with the same id are inherently allied to each other.

### World Cube

Occasionally, some cubes may introduce an enigmatic 'World Cube' as part of its effects. The World Cube is a non-physical cube that controls the behaviour of some world effects, such as more rock appearing when the bottom layer is destroyed. As it cannot die, any modifications to it can bear erratic mutations in how the game plays. To view the current status of the World Cube, press `w` or `SHIFT+w`.

### Death and Hardcore

Normally, upon player death, the game continues as normal, possibly with the option of continuing with the camera cube if they accept player input (e.g., a Shadow). They may also continue crafting, provided they still have fragments, and there is a technical possibility of reviving the player.

However, in hardcore, the player receives one chance, and the game saves on death. Cubes which normally take keyboard transmissions may no longer do so after the player dies, and the MERGE method of autosaving is forced. Of course, crafting is also impossible after this inevitable collapse, and, furthermore, 'Quit' is replaced with 'Quit & Erase.' 

## World Modifiers

### Ease Mode

Ease Mode is a variant of cube spawning rules which reduces the initial variety, it instead expanding gradually over time. This means many of the same few cubes will fall near the beginning of the session, which comes with benefits and risks of its own, but also offers provides *significantly* more accessibility to inexperienced new players.

### Core Defence

Under normal circumstances, it is elementary to survive forever through proper evasion and a reasonable amount of care. Core Defence, however, offers the challenge to defend an additional stationary cube thus granting something else to work with. For the first game, disabling this setting is recommended to allow focus on other aspects of the game.

### Hunger

The Hunger modifier applies a special ability to the world cube, which decrements player 'Resource' count by 4 every minute. If none remain, the system reduces health by the remaining quota. This encourages a more productive style of play, as idling now leads to death.

## Technical

### Scaling

Game difficulty scales over time. For every cube spawned, 1/5 chance that cubes spawn a tick faster, down to every 2 seconds, from 5. Furthermore, to ensure variety and the gradual progression of cube weights, every fallen cube increments the weight of a random cube in its category by a varied percent (1%, 2%, and 3%, for Terrain, Features, and Volatiles, respectively, or a separate calculation if negative) of the total distribution for that category. Occasionally, checks are performed to ensure no cube is lower than a certain percentage of the total weight for its category.

As for whole categories being advanced, Terrain cubes, Features, and Volatiles are normally distributed 80%, 17%, and 3% respectively, every 600 seconds (~10 minutes) decreasing Terrain spawns by 4%, and raising other odds by 2%, up to five times.

### Order of Operations

Abilities cannot realistically activate simultaneously, but instead follow a specific order if they are to conflict. In a single step of a chain, they are as follows:

1. Abilities which incidentally trigger other events in the same action (such as inflicting damage if it receives damage) will complete all abilities in the chain before finishing their own step.
2. In most cases, initiative is granted to the event cube/'defender', which is usually the target cube, rather than the culprit. Damaging and healing are the most potent exceptions, where the attacker/healer receives initiative.
3. World Events, which are events that trigger globally without positional context, are always called last, but follow the same order where relevant.
4. If two or more abilities contend for a single event, then generally the first ability to be added to the cube - or the world's list of listeners if a World Event - will act first. 

It is also important to note that abilities can never chain into themselves, but *may* chain into other instances of themselves. For example, a circumstance where a cube with Thorns attacks another cube with Thorns will result in both instances of Thorns activating, but only once.

### Cube Tags

Cube tags are descriptive tags designed for facilitating search in cube screens, and serve no other purpose. They are as follows: RECOVERY, HEALTH, ATTACK, DEFEND, MOVEMENT, TRANSPORT, FARMING, SCALING, KEYBOARD, MUNDANE, CREATING, FACTORY, CHARGING, ENGINE, LOGIC, RANDOM, BUFF, DEBUFF, and UTILITY. Cubes may possess multiple tags, and they can be applied in search by typing their name (or aliases) into the search input.

## Contributing

If you are interested in contributing/modding content (cubes or abilities) into the project, please see the DESIGN.md included in the source code, for general guidelines. You may also join the Revolt/Stoat community at https://fluxer.gg/3UEVRs1J for additional support.