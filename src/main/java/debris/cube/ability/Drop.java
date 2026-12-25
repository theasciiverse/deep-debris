package debris.cube.ability;

import debris.cube.LocalEvent;

public class Drop extends Ability {
    public Drop() {
        super("drop", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int posBelow = world.toMap(caster.x, caster.y, (short)(caster.z-1));
                    if(world.canMoveInto(posBelow) && !eventCube.id.equals(caster.id)) {
                        world.setCubePosition(eventCube, posBelow, false, caster);
                    }
                    return input;
                });
    }


}
