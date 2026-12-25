package debris.cube.ability;

import debris.cube.LocalEvent;

public class Cuttable extends Ability {
    public Cuttable() {
        super("cuttable", LocalEvent.AfterThisChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.opaque = !(caster.getHealth() < caster.getMaxHealth()/2.0);
                    return input;
                });
    }
}
