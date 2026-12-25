package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.CosmicRay;

public class EngineSolar extends Ability {
    public EngineSolar() {
        super("engine_solar", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube instanceof CosmicRay) {
                        String charge = "Charge";
                        double formerData = caster.customData.getDouble(charge);

                        if(formerData < ability.customData[2]) { //If hasn't reached capacity.
                            ability.customData[0]++;

                            if(ability.customData[0] >= ability.customData[1]) { //If at threshold.
                                caster.customData.put(charge, Math.min(ability.customData[2], formerData+1));
                                ability.customData[0] = 0;
                            }
                            return input;
                        }
                    }
                    return input;
                });
        customData = new double[]{0, 5, 10}; //Ticker, event threshold to generate one power, capacity.
    }

    public EngineSolar setEventsUntilChargeIteration(short eventsUntilIteration) {
        customData[1] = eventsUntilIteration;
        return this;
    }

    public EngineSolar setCapacity(double capacity) {
        customData[2] = capacity;
        return this;
    }

}
