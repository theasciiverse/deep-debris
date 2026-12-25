package debris.cube.ability;

import debris.world.event.WorldEvent;

/**
 * Moves down every tick if the tile below is accessible, and there is no adjacent non-identical cube in the 17 non-above directions.
 */
public class Climbing extends Ability {
    public Climbing() {
        super("climbing", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    if(world.canMoveInto(worldPos-world.area)
                            && !AbilityMethods.isCubeNearbyExcludeLayerAbove(worldPos, caster.id, world)) {
                        //If space below is not opaque and a cube is not nearby.
                        world.setCubePosition(caster, worldPos-world.area, false, caster);
                    }
                    return input;
                });
    }
}
