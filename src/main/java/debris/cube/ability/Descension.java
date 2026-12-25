package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

/**
 * Moves down every set amount of ticks if the tile below is empty, and is currently a set amount of cubes above empty space.
 * The hover value represents the amount of empty space the cube is allowed to hover over. This value is 1 by default. 0 negates all
 * vertical movement provided position below is empty.
 */
public class Descension extends Ability {
    public Descension() {
        super("descension", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] >= ability.customData[2]) {
                        ability.customData[1] = 0;
                        int worldPos = world.toMap(caster.x, caster.y, caster.z);
                        if(world.isPositionEmpty(worldPos-world.area)) { //If space up to the set hover value below is empty,
                            // and space below is not opaque.
                            int shouldFall = 0; //Falls if this value equals the hover value.
                            for(int i = 2; i <= ability.customData[0]+1; i++) {
                                if(world.isPositionEmpty(worldPos-(i*world.area))) {
                                    shouldFall++;
                                }
                            }
                            if(shouldFall == ability.customData[0]) {
                                world.setCubePosition(caster, worldPos-world.area, false, caster);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second*4};
        stacking = true;
    }

    public Descension setHover(short hover) {
        customData[0] = hover;
        return this;
    }

    public Descension setDelay(short delay) {
        customData[2] = delay;
        return this;
    }
}
