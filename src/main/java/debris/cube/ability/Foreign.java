package debris.cube.ability;

import debris.cube.LocalEvent;

public class Foreign extends Ability {
    public Foreign() {
        super("foreign", LocalEvent.BeforeThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            world.killCube(caster, culprit, true);
            return 0;
        });
    }
}
