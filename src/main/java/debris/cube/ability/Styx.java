package debris.cube.ability;

import debris.cube.content.Stone;
import debris.world.event.WorldEvent;

public class Styx extends Ability {
    public Styx() {
        super("styx", WorldEvent.BeforeCubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.z < -100 && !(eventCube instanceof Stone)) {
                        return -1;
                    }
                    return input;
                });
        special = true;
        common = true;
    }
}
