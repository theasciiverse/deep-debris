package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.world.World;

public class MawTeleport extends Ability {
    public MawTeleport() {
        super("maw_teleport", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.hiddenData[2]++;
                    if(ability.hiddenData[1] == 0) { //If customData[] has never been set.
                        ability.customData[0] = world.getCubePos(caster);
                        short[] coords = world.toCoords((int)ability.customData[0]);
                        ability.customData[1] = coords[0];
                        ability.customData[2] = coords[1];
                        ability.customData[3] = coords[2];
                        ability.hiddenData[1] = 1;
                    }
                    if(input != ability.customData[0] && (ability.hiddenData[0] != world.getTicksElapsed() || ability.hiddenData[2] > 0)) {
                        ability.hiddenData[0] = world.getTicksElapsed(); //Method of preventing infinite teleport
                        // recursion by allowing only one teleport per tick.
                        ability.hiddenData[2] = Math.max(0, ability.hiddenData[2]-1);
                        world.setCubePosition(eventCube, (int)ability.customData[0], false, caster);
                    }
                    eventCube.damage(1, caster, false);
                    caster.heal(2, caster, false);
                    return input;
                });
        hiddenData = new double[]{0, 0, 0}; //Index 0 - ticks elapsed. Index 1 - If customData[] has ever been set.
        // Index 2 - Amount of cubes which entered tile.
        customData = new double[]{0, 0, 0, 0};
    }

    public MawTeleport setTeleportPosition(int position, World world) {
        customData[0] = position;
        short[] coords = world.toCoords(position);
        customData[1] = coords[0];
        customData[2] = coords[1];
        customData[3] = coords[2];

        hiddenData[1] = 1;

        return this;
    }
}
