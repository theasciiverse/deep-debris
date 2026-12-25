package debris.cube.ability;

import debris.cube.LocalEvent;

public class ThickComplement extends Ability {
    public ThickComplement() {
        super("thick_complement", LocalEvent.BeforeCubeCreatesHere,
                (caster, culprit, eventCube, world, ability, input) -> -1);
    }
}
