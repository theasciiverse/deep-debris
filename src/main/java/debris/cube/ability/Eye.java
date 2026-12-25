package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Eye extends Ability {
    public Eye() {
        super("eye", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        List<Cube> randomList = AbilityMethods.getRandomCubeListAtLayer(world, caster.z);
                        randomList.get(world.rand.nextInt(randomList.size())).damage(ability.customData[2], caster,
                                false);
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*5, 1};
    }

    public Eye setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public Eye setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
