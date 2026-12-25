package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Sooch;
import debris.world.CreationType;

public class CoremineAbility extends Ability {
    public CoremineAbility() {
        super("coremine", LocalEvent.AfterThisKills,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.z < caster.z) { //If the killed cube was below.
                        world.createCube(new Sooch(), caster.x, caster.y, caster.z, false, caster, CreationType.CUBE);
                        int eventPos = world.getCubePos(eventCube);
                        if(world.canMoveInto(eventPos)) {
                            world.setCubePosition(caster, eventPos, false, caster);
                        }
                    }
                    return input;
                });
    }
}
