package debris.cube.ability;

import debris.cube.LocalEvent;

public class Retort extends Ability {
    public Retort() {
        super("retort", LocalEvent.BeforeThisGainsAbility,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, culprit)) {
                        Ability pending = caster.pendingAbility;
                        if(pending instanceof Poison) {
                            culprit.addAbility(new Poison().setPoison(pending.customData[0]), caster, false);
                        } else if(pending instanceof Withering) {
                            culprit.addAbility(new Withering().setWither(pending.customData[0]), caster, false);
                        }
                    }
                    return input;
                });
    }
}
