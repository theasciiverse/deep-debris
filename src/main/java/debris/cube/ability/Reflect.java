package debris.cube.ability;

import debris.cube.LocalEvent;

public class Reflect extends Ability {
    public Reflect() {
        super("reflect", LocalEvent.AfterThisChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster != culprit) {
                        if(input < 0 && !AbilityMethods.isAlly(caster, culprit)) { //If damage, not heal, not ally,
                            // and not self.
                            culprit.damage(Math.min(Math.abs(input), ability.customData[0]), culprit, false);
                        } else if(input > 0) { //If heal
                            culprit.heal(Math.min(input, ability.customData[0]), culprit, false);
                        }
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Reflect setCapacity(double cap) {
        customData[0] = cap;
        return this;
    }
}
