package debris.cube.ability;

import debris.cube.LocalEvent;

public class Spell extends Ability {
    public Spell() {
        super("spell", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            world.killCube(caster, caster, true);
            return input;
        });
        common = true;
    }
}
