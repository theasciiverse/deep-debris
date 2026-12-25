# In-game Console

This document intends to detail all commands and their parameters for the in-game console, which can be accessed using `!` (default) while in a world. This file is separate from the README as its contents are in no way required to play the game as intended, and to do so aids in organizing large chunks of information away from each other to avoid overwhelming players. Furthermore, commands are sandbox and debug tools - using them will mark the save file permanently.

## How Commands Work

Commands have consistent formatting and use parameters to adjust their base behaviour. The first step is the base command, followed by any parameter it has. Parameters, organized by the presence of `--` at the start of their definition, are order-independent and thus can be defined in any arrangement so long as the required formatting is correct. However, each parameter may require any number of values following it. Keep in mind the command will error and return a related log to the `debris.log` file if any section is incorrect. Continuing, if the basic formatting of the command is incorrect, the text will be highlighted in bright red; this does not take into account required parameter values, but will identify if a parameter itself, for example, does not exist. 

## Commands

Each command here is sorted first by the base, then the parameters, and then values that must follow those parameters.

### `reveal`

Adds a cube, or a set of cubes, to the 'REPLICATE' menu. They can then be replicated and crafted as normal.
E.g. `reveal --scope 3 dummy` or `reveal --scope all --all`

- `scope` - The scope of cubes forcibly to reveal in the 'craftable' (but not 'replicated') menu.
  - `1`/`all` - Reveal all cubes, even those which aren't in that particular world's spawning pool.
  - `2`/`world` - Reveal only cubes which are in the current world's spawning pool.
  - `3`/`specific` - Reveal a specific cube. Requires another value to be specified.
    - `[cube_id]` - The id of the cube to reveal. This is not the translated name, but as translations are based on id, they can be viewed from a translation file.
- `all` - If assigned, tokens and uniques will not be ignored when revealing for `world` and `all` scopes.

### `xp`

Add or set the wisdom value.
E.g. `xp --set 1000`

- `set` - Set the current wisdom value. Total will not be affected. 
  - `[value]` - The value to set to.
- `add`
  - `[value]` - The value to add. Total will be affected, therefore this value cannot be negative.

### `conjure`

Add or set fragment values.
E.g. `conjure --type m --add 50` or `conjure --set 100` 

- `type` - The fragment type to adjust. Resource, struct, life, etc. If this parameter is not present, *all* fragment types will be adjusted.
  - `1`/`r`/`resource`
  - `2`/`s`/`struct`
  - `3`/`l`/`life`
  - `4`/`e`/`energy`
  - `5`/`m`/`mind`
  - `6`/`c`/`chaos`
- `set` - Set the current wisdom value. Total will not be affected.
    - `[value]` - The value to set to.
- `add`
    - `[value]` - The value to add.

### `fill`

Fill layer(s) with a specified cube.
E.g. `fill --id bricks --range 9 10 --preserve-faction` will fill each tile of layers 9 and 10 with Bricks, preserving its default Construct faction. 

- `id`/`cube` - The id of the cube to fill with.
  - `[cube_id]` - The id of the cube to fill with. This is not the translated name, but as translations are based on id, they can be viewed from a translation file.
- `range` - Defines the Z layers to fill. If unset, this will assume layer 0.
  - `[value]` - The Z layer to fill. If no end value is set, will assume start value as the end value.
  - `[value] [value]` The start and end Z layers to fill, both inclusive.
- `preserve-faction` - If assigned, the cube's default factions will be preserved.
- `loud` - If assigned, each cube creation will engage creation events in the world, with the world cube as the culprit.
- `count` - Set the quantity of the specified cube to be created.
  - `[value]` - The quantity to spawn. This must be less than or equal to the MAXIMUM_4D value (normally 50).
- `chance` - Allows defining a specified chance for a cube to successfully spawn, applying to each item specified in `count`. This is normally 100%.
  - `[value]` - The chance for an individual cube to be spawned, from 0-100, allowing doubles.

### `clear`

Kill/Exile all or a list of cubes from the specified layers.
E.g. `clear --range 3 6 --ids cobblestone toadstool --loud` will kill all cobblestone and toadstool cubes in layers 3 through 6, causing cobblestone to trigger its death event.

- `ids` - The ids of cubes to clear. If this is not specified, the command will target all cubes.
  - `[cube_id]`... - The ids of the cube to clear. This is not the translated name, but as translations are based on id, they can be viewed from a translation file.
- `range` - The start and end Z layers to clear, both inclusive. If no end value is set, will assume start value as the end value.
- `loud` - If assigned, the command will kill instead of exile, with the world cube as the culprit.
- `unsafe` - Assignment will allow the player and tether core cubes to be deleted this way. This is irrelevant if ids are specified explicitly.
