package debris.cube.ability;

import debris.cube.LocalEvent;

public class Feeding extends Ability {
    public Feeding() {
        super("feeding", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(input>0) {
                        caster.changeMaxHealth(ability.customData[0], caster, false);
                        caster.heal(ability.customData[0], caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Feeding setStack(short stack) {
        customData[0] = stack;
        return this;
    }
}
