package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Swap extends Ability {
    public Swap() {
        super("swap", LocalEvent.AfterThisEntersCube,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> cubesAtPreviousPosition = world.cubes.get((int)input);
                    if(cubesAtPreviousPosition == null || cubesAtPreviousPosition.size() < world.MAXIMUM_4D) {
                        world.setCubePosition(eventCube, (int)input, false, caster);
                    }
                    return input;
                });
    }
}
