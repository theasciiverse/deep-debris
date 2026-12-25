package debris.cube.ability;

import debris.cube.LocalEvent;

public class Strength extends Ability {
    public Strength() {
        super("strength", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> input+ability.customData[0]);
        customData = new double[]{1};
        stacking = true;
        common = true;
    }

    public Strength setStrength(double strength) {
        customData[0] = strength;
        return this;
    }
}
