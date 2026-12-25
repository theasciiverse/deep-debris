package debris.cube.ability;

import debris.cube.LocalEvent;

public class Rattle extends Ability {
    public Rattle() {
        super("rattle", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, culprit) && caster != culprit) {
                        //If damage, not heal, not ally, and not self.
                        culprit.addAbility(new Withering().setWither(ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Rattle setWither(double wither) {
        customData[0] = wither;
        return this;
    }
}
