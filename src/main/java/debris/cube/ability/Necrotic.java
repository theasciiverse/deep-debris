package debris.cube.ability;

import debris.cube.LocalEvent;

public class Necrotic extends Ability {
    public Necrotic() {
        super("necrotic", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        eventCube.addAbility(new Withering().setWither(ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Necrotic setNecrosis(double necrosis) {
        customData[0] = necrosis;
        return this;
    }
}
