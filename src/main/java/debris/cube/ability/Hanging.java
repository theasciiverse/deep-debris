package debris.cube.ability;

import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

/**
 * Moves down every tick if the tile below is accessible, and there is no adjacent cube in the 26 adjacent directions or here.
 */
public class Hanging extends Ability {
    public Hanging() {
        super("hanging", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    List<Cube> cubesHere = world.cubes.get(worldPos);
                    if(world.canMoveInto(worldPos-world.area)
                            && !AbilityMethods.isCubeNearby(worldPos, null, world)
                            && (cubesHere == null || cubesHere.isEmpty() || cubesHere.size() == 1)) {
                        //If space below is not opaque and a cube is not nearby.
                        world.setCubePosition(caster, worldPos-world.area, false, caster);
                    }
                    return input;
                });
    }
}
