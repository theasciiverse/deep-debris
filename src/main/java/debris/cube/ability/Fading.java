package debris.cube.ability;

import debris.cube.LocalEvent;

public class Fading extends Ability {
    public Fading() {
        super("fading", LocalEvent.BeforeThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            world.killCube(caster, caster, true);
            return 0;
        });
    }
}
