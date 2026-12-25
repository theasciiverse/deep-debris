package debris.cube.ability;

import debris.Game;
import debris.MathUtil;
import debris.world.event.WorldEvent;

public class EngineFragmentation extends Ability {
    public EngineFragmentation() {
        super("engine_fragmentation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        String charge = "Charge";
                        double formerData = caster.customData.getDouble(charge);

                        int fragSum = 0;
                        if(formerData < ability.customData[2]) {
                            for(int i = 0; i < caster.fragments.length; i++) {
                                fragSum+=caster.fragments[i];
                                caster.fragments[i] = 0;
                            }

                            caster.customData.put(charge, Math.min(ability.customData[2],
                                    MathUtil.round(formerData+(fragSum/ability.customData[3]), 2)));
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 35, 10}; //Ticker, tick threshold, capacity, fragment threshold to generate 1 power.
    }

    public EngineFragmentation setTicksUntilChargeIteration(short ticksUntilIteration) {
        customData[1] = ticksUntilIteration;
        return this;
    }

    public EngineFragmentation setCapacity(double capacity) {
        customData[2] = capacity;
        return this;
    }

    public EngineFragmentation setDivider(short divider) {
        customData[3] = divider;
        return this;
    }
}
