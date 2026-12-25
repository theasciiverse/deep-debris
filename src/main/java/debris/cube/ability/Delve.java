package debris.cube.ability;

import debris.cube.LocalEvent;

public class Delve extends Ability {
    public Delve() {
        super("delve", LocalEvent.AfterThisEntersCube,
                (caster, culprit, eventCube, world, ability, input) -> {
                    world.setCubeIndexZero(caster);
                    return input;
                });
    }
}
