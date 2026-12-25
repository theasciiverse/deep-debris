package debris.cube.ability;

import debris.cube.LocalEvent;

public class Hypertrophy extends Ability {
    public Hypertrophy() {
        super("hypertrophy", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.heal(ability.customData[0], caster, false);
                    return input;
                });
        customData = new double[]{1};
    }

    public Hypertrophy setHeal(double heal) {
        customData[0] = heal;
        return this;
    }
}
