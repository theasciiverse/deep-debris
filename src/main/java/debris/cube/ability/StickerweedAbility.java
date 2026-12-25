package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Thorn;
import debris.world.CreationType;

public class StickerweedAbility extends Ability {
    public StickerweedAbility() {
        super("stickerweed", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        int above = world.getCubePos(eventCube);
                        if(!AbilityMethods.isCubeIdAtPosition("thorn", above, world)) {
                            world.createCube(new Thorn(), above, false, caster, CreationType.CUBE);
                        }
                    }
                    return input;
                });
    }
}
