package debris.cube.ability;

import debris.cube.LocalEvent;

public class Infertile extends Ability {
    public Infertile() {
        super("infertile", LocalEvent.AfterThisCreatesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    eventCube.damage(ability.customData[0], caster, true);
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Infertile setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
