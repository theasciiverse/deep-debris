package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class Range extends Ability {
    public Range() {
        super("range", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        IntList targetPositions =
                                AbilityMethods.getCardinalPositionsAtDistance(world.getCubePos(caster), world, (int)ability.customData[3]);

                        List<Cube> cubeList;
                        for(int i : targetPositions) {
                            if(!world.isPositionEmpty(i)) {
                                cubeList = world.cubes.get(i);
                                if(!AbilityMethods.isAlly(caster, cubeList.get(cubeList.size()-1))) {
                                    cubeList.get(cubeList.size()-1).damage(ability.customData[2], caster, false);
                                }
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 2, 2};
    }

    public Range setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public Range setDamage(double damage) {
        customData[2] = damage;
        return this;
    }

    public Range setRange(int range) {
        customData[3] = range;
        return this;
    }
}
