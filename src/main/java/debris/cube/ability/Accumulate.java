package debris.cube.ability;

import debris.cube.LocalEvent;

public class Accumulate extends Ability {
    public Accumulate() {
        super("accumulate", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.id.equals(caster.id) && eventCube.living) {
                        caster.changeMaxHealth(eventCube.getMaxHealth(), caster, false);
                        caster.heal(eventCube.getHealth(), caster, false);
                        world.killCube(eventCube, caster, true);
                    }
                    return input;
                });
    }
}
