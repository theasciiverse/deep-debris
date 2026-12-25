package debris.cube.ability;

import debris.cube.LocalEvent;

public class BaneGiants extends Ability {
    public BaneGiants() {
        super("bane_giants", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) ->
                        input+(eventCube.getAbilities().size()*ability.customData[0]));
        customData = new double[]{1};
    }

    public BaneGiants setStrengthPerAbility(double strength) {
        customData[0] = strength;
        return this;
    }
}
