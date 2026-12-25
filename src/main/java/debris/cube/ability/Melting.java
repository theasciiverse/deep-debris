package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Lava;
import debris.world.CreationType;

public class Melting extends Ability {
    public Melting() {
        super("melting", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.id.equals("lava")) {
                        int casterPos = world.getCubePos(caster);
                        world.createCube(new Lava(), casterPos, false, caster, CreationType.CUBE);
                        world.killCube(caster, caster, false);
                    }
                    return input;
                });
    }
}
