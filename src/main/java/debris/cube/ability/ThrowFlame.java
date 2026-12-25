package debris.cube.ability;

import debris.Game;
import debris.cube.content.Flame;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class ThrowFlame extends Ability {
    public ThrowFlame() {
        super("throw_flame", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        IntList targetPositions = AbilityMethods.getCardinalPositionsAtDistance(world.getCubePos(caster), world, 2);

                        for(int i : targetPositions) {
                            if(!world.isPositionEmpty(i) && !AbilityMethods.isPositionOnlyCubeIds(List.of("flame", "flamethrower"), i, world)) {
                                world.createCube(new Flame(), i, false, caster, CreationType.CUBE);
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 2};
    }

    public ThrowFlame setTicksUntilFlame(short ticksUntilFlame) {
        customData[1] = ticksUntilFlame;
        return this;
    }
}
