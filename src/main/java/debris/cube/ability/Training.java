package debris.cube.ability;

import debris.cube.LocalEvent;

public class Training extends Ability {
    public Training() {
        super("training", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    String charge = "Charge";
                    double formerData = caster.customData.getDouble(charge);

                    if(input > 0 && formerData < ability.customData[0]) { //If hasn't reached capacity.
                        caster.customData.put(charge, formerData+1);
                    }

                    return input;
                });
        customData = new double[]{7};
    }

    public Training setCapacity(double capacity) {
        customData[0] = capacity;
        return this;
    }

}
