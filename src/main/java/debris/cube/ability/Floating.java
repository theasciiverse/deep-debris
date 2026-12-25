package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

/**
 * Moves up every tick if the tile above is accessible, and is currently below set threshold of cubes above opaque
 * space.
 * The floating value represents the amount of empty space the cube is allowed. This value is 1 by default. 0 disallows
 * most upward vertical movement but will move out of opaque spaces.
 */
public class Floating extends Ability {
    public Floating() {
        super("floating", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] < ability.customData[2]) {
                        return input;
                    }
                    ability.customData[1] = 0;
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    if(world.canMoveInto(worldPos+world.area)) { //If space up to the set hover value below is empty,
                        // and space below is not opaque.
                        boolean shouldRise = false; //Falls if this value equals the hover value.
                        if(ability.customData[0] > 0) {
                            for(int i = 1; i <= ability.customData[0]; i++) {
                                if(AbilityMethods.isListOfPositionOpaque(worldPos-(i*world.area), world)) {
                                    shouldRise = true;
                                    break;
                                }
                            }
                        }
                        List<Cube> here = world.cubes.get(worldPos);
                        if(here == null || here.isEmpty()) {return input;}
                        if(here.size() > 1 && here.stream().anyMatch(
                                c -> c != caster && c.opaque)) { //If sharing a space with something else.
                            shouldRise = true;
                        }
                        if(shouldRise) {
                            world.setCubePosition(caster, worldPos+world.area, false, caster);
                        }
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second};
        stacking = true;
        common = true;
    }

    public Floating setFloat(short floating) {
        customData[0] = floating;
        return this;
    }

    public Floating setFloatRate(int ticksToRise) {
        customData[2] = ticksToRise;
        return this;
    }
}
