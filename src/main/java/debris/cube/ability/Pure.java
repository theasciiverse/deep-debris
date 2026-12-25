package debris.cube.ability;

import debris.cube.LocalEvent;

public class Pure extends Ability {
    public Pure() {
        super("pure", LocalEvent.BeforeThisGainsAbility,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, culprit)) {
                        if(caster.pendingAbility instanceof Poison
                                || caster.pendingAbility instanceof Withering
                                || caster.pendingAbility instanceof Curse) {
                            input = 0;
                        }
                    }
                    return input;
                });
    }
}
