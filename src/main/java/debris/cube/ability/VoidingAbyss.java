package debris.cube.ability;

import debris.world.event.WorldEvent;

public class VoidingAbyss extends Ability {
    public VoidingAbyss() {
        super("voiding_abyss", WorldEvent.AfterCubeMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.z < world.lowestLayer-2 && world.rand.nextInt(100) < ability.customData[0]) {
                        //10% chance every move.
                        world.killCube(eventCube, caster, false);
                    }
                    return input;
                });
        customData = new double[]{10};
        special = true;
        common = true;
    }
}
