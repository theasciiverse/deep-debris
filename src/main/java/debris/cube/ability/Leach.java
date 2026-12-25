package debris.cube.ability;

import debris.cube.LocalEvent;

public class Leach extends Ability {
    public Leach() {
        super("leach", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster != eventCube) {
                        caster.heal(Math.min(input, ability.customData[0]), culprit, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Leach setLeach(double leaching) {
        customData[0] = leaching;
        return this;
    }
}
