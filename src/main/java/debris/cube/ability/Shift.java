package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Shift extends Ability {
    public Shift() {
        super("shift", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> originalBelow = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(originalBelow == null) {return input;}
                    List<Cube> below = new ArrayList<>(originalBelow);
                    if(!below.isEmpty()) {
                        world.setCubeIndexLast(below.get(0));
                    }
                    return input;
                });
    }
}
