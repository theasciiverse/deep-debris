package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Equilibrium extends Ability {
    public Equilibrium() {
        super("equilibrium", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        String charge = "Charge";
                        double formerData = caster.customData.getDouble(charge);

                        if(formerData > ability.customData[2]) {
                            caster.customData.put(charge, formerData-1);
                        } else if(formerData < ability.customData[2]) {
                            caster.customData.put(charge, formerData+1);
                        }

                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*60, 1};
        common = true;
    }

    public Equilibrium setTicksUntilChargeIteration(short ticksUntilIteration) {
        customData[1] = ticksUntilIteration;
        return this;
    }

    public Equilibrium setEquilibrium(double goal) {
        customData[2] = goal;
        return this;
    }
}
