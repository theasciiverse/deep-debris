package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.cube.content.Heart;
import debris.world.CreationType;

import java.util.List;

public class Happy extends Ability {
    public Happy() {
        super("happy", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> oldCubes = world.cubes.get((int)input);
                    if(!AbilityMethods.isCubeIdAtPosition("heart", (int)input, world) && (oldCubes == null || oldCubes.isEmpty() || oldCubes.size() < world.MAXIMUM_4D)) {
                        world.createCube(new Heart(), (int)input, false, caster, CreationType.CUBE);
                    }
                    return input;
                });
    }
}
