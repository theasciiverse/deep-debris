package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Sift extends Ability {
    public Sift() {
        super("sift", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> originalBelow = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(originalBelow == null) {return input;}
                    List<Cube> below = new ArrayList<>(originalBelow);
                    if(!below.isEmpty()) {
                        for(Cube cube : below) {
                            int shift = world.rand.nextInt(3);
                            switch(shift) {
                                case 0:
                                    break;
                                case 1:
                                    world.setCubeIndexZero(cube);
                                    break;
                                case 2:
                                    world.setCubeIndexLast(cube);
                                    break;
                            }
                        }
                    }
                    return input;
                });
    }
}
