package debris.cube.ability;

import debris.cube.LocalEvent;

public class Weakness extends Ability {
    public Weakness() {
        super("weakness", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> input-ability.customData[0]);
        customData = new double[]{1};
        stacking = true;
        common = true;
        playerMayRemove = false;
    }

    public Weakness setWeakness(double weakness) {
        customData[0] = weakness;
        return this;
    }
}
