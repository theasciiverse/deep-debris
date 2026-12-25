package debris.cube.ability;

import debris.cube.LocalEvent;

public class SensePressureGate extends Ability {
    public SensePressureGate() {
        super("sense_pressure_gate", LocalEvent.AfterCubeEntersAboveThis, (caster, culprit, eventCube, world, ability, input) -> {
            AbilityMethods.genericTransferChargeLowest(world, caster, ability, ability.customData[1], true);
            return input;
        });
        customData = new double[]{3, 2};
        addComplement(new Wirable().setCapacity(customData[0]));
    }

    public SensePressureGate setCapacity(short capacity) {
        customData[0] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }

    public SensePressureGate setTransferAmount(short transferAmount) {
        customData[1] = transferAmount;
        return this;
    }
}
