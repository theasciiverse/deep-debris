package debris.cube.ability;

import debris.Game;
import debris.cube.content.Air;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

public class AirVent extends Ability {
    public AirVent() {
        super("air_vent", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                // liquid, or non-opaque directions.
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                for(int adj : IntList.of(cPos-world.size*world.size, cPos+world.area)) {
                    if(world.canMoveInto(adj) || AbilityMethods.isAbilityContainedInAllCubes("Liquid",
                            world.cubes.get(adj))) {
                        world.createCube(new Air(), adj, false, caster, CreationType.CUBE);
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*45};
    }
}
