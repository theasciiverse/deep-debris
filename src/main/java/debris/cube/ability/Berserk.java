package debris.cube.ability;

import debris.cube.LocalEvent;

public class Berserk extends Ability {
    public Berserk() {
        super("berserk", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) ->
                        input+(int)(ability.customData[0]*((caster.getMaxHealth()-caster.getHealth())/((int)ability.customData[1]))));
        customData = new double[]{1,6};
        stacking = true;
    }

    public Berserk setStrength(double strength) {
        customData[0] = strength;
        return this;
    }

    public Berserk setThreshold(double threshold) {
        customData[1] = threshold;
        return this;
    }
}
