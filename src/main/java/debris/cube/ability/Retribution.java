package debris.cube.ability;

import debris.cube.LocalEvent;

public class Retribution extends Ability {
    public Retribution() {
        super("retribution", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, culprit) && caster != culprit) { //If damage, not heal, not
                        // ally, and not self.
                        culprit.addAbility(new Curse().setCurse(ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Retribution setCurse(double curse) {
        customData[0] = curse;
        return this;
    }
}
