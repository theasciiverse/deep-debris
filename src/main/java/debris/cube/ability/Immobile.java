package debris.cube.ability;

import debris.cube.LocalEvent;

public class Immobile extends Ability {
    public Immobile() {
        super("immobile", LocalEvent.BeforeThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> world.getCubePos(caster));
        common = true;
    }
}
