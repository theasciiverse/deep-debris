package debris.cube.ability;

import debris.cube.LocalEvent;

public class Precharged extends Ability {
    public Precharged() {
        super("precharged", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    String charge = "Charge";
                    double formerData = caster.customData.getDouble(charge);
                    if(formerData > 0) {
                        caster.customData.put(charge, formerData+ability.customData[0]);
                    } else {
                        caster.customData.put(charge, ability.customData[0]);
                    }

                    return input;
                });
        customData = new double[]{5};
    }

    public Precharged setInitialCharge(int charge) {
        customData[0] = charge;
        return this;
    }
}
