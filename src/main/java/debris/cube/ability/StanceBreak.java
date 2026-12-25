package debris.cube.ability;

import debris.cube.LocalEvent;

public class StanceBreak extends Ability {
    public StanceBreak() {
        super("stance_break", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.removeAllAbility("armour", caster, false);
                    return input;
                });
        customData = new double[]{1};
        special = true;
    }
}
