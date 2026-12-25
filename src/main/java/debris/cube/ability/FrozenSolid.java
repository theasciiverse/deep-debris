package debris.cube.ability;

import debris.cube.LocalEvent;

public class FrozenSolid extends Ability {
    public FrozenSolid() {
        super("frozen_solid", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    byte change = (byte)Math.min(20, Math.max(0, eventCube.z)/20);
                    eventCube.changeMaxHealth(change, culprit, false);
                    eventCube.heal(change, culprit, false);
                    return input;
                });
    }
}
