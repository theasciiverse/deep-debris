package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class EngineHydroelectric extends Ability {
    public EngineHydroelectric() {
        super("engine_hydroelectric", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(AbilityMethods.isAbilityContainedInCube("liquid", eventCube)) {
                        int posBelow = world.toMap(caster.x, caster.y, (short)(caster.z-1));
                        List<Cube> cubeListBelow = world.cubes.get(posBelow);
                        if(cubeListBelow == null || cubeListBelow.isEmpty()) {
                            String charge = "Charge";
                            double formerData = caster.customData.getDouble(charge);

                            if(formerData < ability.customData[2]) { //If hasn't reached capacity.
                                ability.hiddenData[0] = 1;
                                ability.customData[0]++;

                                ability.makeAbilitySoundRequest(world);
                                world.setCubePosition(eventCube, posBelow, false, caster);

                                if(ability.customData[0] >= ability.customData[1]) { //If at threshold.
                                    caster.customData.put(charge, Math.min(ability.customData[2], formerData+1));
                                    ability.customData[0] = 0;
                                }
                                return input;
                            }
                        }
                    }
                    ability.hiddenData[0] = 0;
                    return input;
                });
        hiddenData = new double[]{1}; //This is used by the animation to determine if it should play.
        customData = new double[]{0, 5, 20}; //Ticker, event threshold to generate one power, capacity.
    }

    public EngineHydroelectric setEventsUntilChargeIteration(short eventsUntilIteration) {
        customData[1] = eventsUntilIteration;
        return this;
    }

    public EngineHydroelectric setCapacity(double capacity) {
        customData[2] = capacity;
        return this;
    }

}
