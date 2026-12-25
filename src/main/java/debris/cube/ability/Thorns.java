package debris.cube.ability;

import debris.cube.LocalEvent;

public class Thorns extends Ability {
    public Thorns() {
        super("thorns", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, culprit) && caster != culprit) { //If damage, not heal, not
                        // ally, and not self.
                        culprit.damage(ability.customData[0], caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
        common = true;
    }

    public Thorns setThorns(double thorns) {
        customData[0] = thorns;
        return this;
    }
}
