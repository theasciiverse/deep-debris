package debris.cube.ability;

import debris.cube.LocalEvent;

public class Conceal extends Ability {
    public Conceal() {
        super("conceal", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    world.setCubeIndexLast(caster);
                    return input;
                });
    }
}
