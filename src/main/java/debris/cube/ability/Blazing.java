package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Wildfire;
import debris.world.CreationType;

public class Blazing extends Ability {
    public Blazing() {
        super("blazing", LocalEvent.AfterThisKills,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!eventCube.id.equals("wildfire")) {
                        world.createCube(new Wildfire(), eventCube.x, eventCube.y, eventCube.z, false, caster,
                                CreationType.CUBE);
                    }
                    return input;
                });
    }
}
