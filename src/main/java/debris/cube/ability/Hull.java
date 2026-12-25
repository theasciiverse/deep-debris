package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.List;

public class Hull extends Ability {
    public Hull() {
        super("hull", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[1] = 0;

                IntList cardinals = AbilityMethods.getCardinalPositionsUpDown(world.getCubePos(caster), world);

                List<Cube> list;
                int success = 0;
                for(int c : cardinals) {
                    list = world.cubes.get(c);
                    if(list != null && !list.isEmpty()) {
                        success++;
                        if(success >= ability.customData[2]) {
                            return input;
                        }
                    }
                }

                //If insufficient success, the cube dies.
                world.killCube(caster, caster, false);

            }
            return input;
        });
        customData = new double[]{0, (double)(Game.second), 2};
    }

    public Hull setTimer(short timer) {
        customData[0] = timer;
        return this;
    }

    public Hull setCardinalRequirement(short req) {
        customData[2] = req;
        return this;
    }
}
