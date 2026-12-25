package debris.cube.ability;

import debris.cube.LocalEvent;

public class Repair extends Ability {
    public Repair() {
        super("repair", LocalEvent.AfterThisEntersCube,
                (caster, culprit, eventCube, world, ability, input) -> {
                    eventCube.heal(ability.customData[0], caster, false);
                    return input;
                });
        customData = new double[]{1};
    }

    public Repair setHeal(double heal) {
        customData[0] = heal;
        return this;
    }
}
