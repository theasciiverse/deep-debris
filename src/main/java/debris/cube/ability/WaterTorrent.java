package debris.cube.ability;

import debris.Game;
import debris.cube.CubeRegistry;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class WaterTorrent extends Ability {
    public WaterTorrent() {
        super("water_torrent", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) { //Every thirty seconds, produce water in six empty,
                // liquid, or non-opaque directions.
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                for(int adj : AbilityMethods.getCardinalPositionsUpDown(cPos, world)) {
                    if(world.canMoveInto(adj) || AbilityMethods.isAbilityContainedInAllCubes("liquid",
                            world.cubes.get(adj))) {
                        world.createCube(CubeRegistry.getRegistry().fromId("water"), adj, false, caster,
                                CreationType.CUBE);
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*30};
    }

    public WaterTorrent setTicksUntilCreation(short ticksUntilCreation) {
        customData[1] = ticksUntilCreation;
        return this;
    }
}
