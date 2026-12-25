package debris.cube.ability;

import debris.cube.LocalEvent;

public class Sting extends Ability {
    public Sting() {
        super("sting", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        eventCube.damage(ability.customData[0], caster, false);
                        caster.damage(ability.customData[0], caster, false);
                    }
                    return input;
                });
        customData = new double[]{2};
        stacking = true;
    }

    public Sting setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
