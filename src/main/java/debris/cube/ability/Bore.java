package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Bore extends Ability {
    public Bore() {
        super("bore", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        List<Cube> cubesBelow = world.cubes.get(world.getCubePos(caster)-world.area);
                        if(cubesBelow != null && !cubesBelow.isEmpty()) {
                            Cube next = cubesBelow.get(cubesBelow.size()-1);
                            if(!AbilityMethods.isAlly(caster, next)) {
                                cubesBelow.get(cubesBelow.size()-1).damage(ability.customData[2], caster, false);
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 1};
        common = true;
    }

    public Bore setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public Bore setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
