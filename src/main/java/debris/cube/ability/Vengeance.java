package debris.cube.ability;

import debris.cube.LocalEvent;

public class Vengeance extends Ability {
    public Vengeance() {
        super("vengeance", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    world.resetUnique(caster);
                    return input;
                });
        this.special = true;
    }
}
