package debris.cube.ability;

import debris.world.event.WorldEvent;

/**
 * Moves down every tick if the tile below is accessible, and is currently a set amount of cubes above empty space.
 * The hover value represents the amount of movable space the cube is allowed to hover over. This value is 1 by default. 0 negates all
 * vertical movement provided position below is movable.
 */
public class Sinking extends Ability {
    public Sinking() {
        super("sinking", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    if(world.canMoveInto(worldPos-world.area)) { //If space up to the set hover value below is empty,
                        // and space below is not opaque.
                        int shouldFall = 0; //Falls if this value equals the hover value.
                        for(int i = 2; i <= ability.customData[0]+1; i++) {
                            if(world.canMoveInto(worldPos-(i*world.area))) {
                                shouldFall++;
                            }
                        }
                        if(shouldFall == ability.customData[0]) {
                            world.setCubePosition(caster, worldPos-world.area, false, caster);
                        }
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
        playerMayRemove = false;
        common = true;
    }

    public Sinking setHover(short hover) {
        customData[0] = hover;
        return this;
    }
}
