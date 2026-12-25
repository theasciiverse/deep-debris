package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class Pressure extends Ability {
    public Pressure() {
        super("pressure", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        IntList adjacent = AbilityMethods.getCardinalPositionsUpDown(world.getCubePos(caster), world);
                        List<Cube> cubeList;
                        boolean willDamage = true;
                        for(int pos : adjacent) {
                            cubeList = world.cubes.get(pos);
                            if(cubeList == null || cubeList.isEmpty()) { //If there is no list, ability not applicable.
                                willDamage = false;
                                break;
                            }
                        }
                        if(willDamage) {
                            for(int pos : adjacent) {
                                cubeList = world.cubes.get(pos);
                                if(!AbilityMethods.isAlly(caster, cubeList.get(cubeList.size()-1))) {
                                    cubeList.get(cubeList.size()-1).damage(caster.getHealth(), caster, false);
                                }
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second};
    }

    public Pressure setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }
}
