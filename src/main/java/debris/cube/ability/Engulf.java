package debris.cube.ability;

import debris.cube.LocalEvent;

public class Engulf extends Ability {
    public Engulf() {
        super("engulf", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        eventCube.damage(ability.customData[0], caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Engulf setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
