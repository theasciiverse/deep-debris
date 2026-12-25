package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Melee extends Ability {
    public Melee() {
        super("melee", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        List<Cube>[] adjacent = AbilityMethods.getCardinalCubesUp(world.getCubePos(caster), world);
                        for(List<Cube> cubeList : adjacent) {
                            if(cubeList == null || cubeList.isEmpty()) { //If there is no list, skip.
                                continue;
                            }
                            if(!AbilityMethods.isAlly(caster, cubeList.get(cubeList.size()-1))) {
                                cubeList.get(cubeList.size()-1).damage(ability.customData[2], caster, false);
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*2, 1};
        common = true;
    }

    public Melee setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public Melee setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
