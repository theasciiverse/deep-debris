package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Bee;
import debris.world.CreationType;
import it.unimi.dsi.fastutil.ints.IntList;

public class SummonBees extends Ability {
    public SummonBees() {
        super("summon_bees", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Acquire all movable positions.
                    IntList spawnable = AbilityMethods.getMovablePositionsAtLayer(world, caster.z);
                    //Iterate over movable positions (removing position from list if cap is reached there).
                    for(int i = 0; i < ability.customData[0]; i++) {
                        if(spawnable.isEmpty()) {break;}
                        int randIndex = world.rand.nextInt(spawnable.size());
                        int randPos = spawnable.getInt(randIndex);

                        if(world.canMoveInto(randPos)) {
                            world.createCube(new Bee(), randPos, false, caster, CreationType.CUBE);
                        } else {
                            spawnable.removeInt(randIndex);
                        }
                    }

                    return input;
                });
        customData = new double[]{256};
    }

    public SummonBees setSummons(double summonCount) {
        customData[0] = summonCount;
        return this;
    }
}
