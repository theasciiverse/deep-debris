package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Rebound extends Ability {
    public Rebound() {
        super("rebound", LocalEvent.BeforeCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int twoAbovePos = world.getCubePos(caster)+world.area*2;

                    boolean canMoveInto;
                    List<Cube> cubeListOriginal = world.cubes.get(twoAbovePos);
                    if(cubeListOriginal == null || cubeListOriginal.isEmpty()) {
                        canMoveInto = true;
                    } else {
                        List<Cube> cubeList = new ArrayList<>(cubeListOriginal);
                        cubeList.remove(eventCube); //Remove the cube in question to prevent it from being detected as an obstruction to itself.

                        if(cubeList.isEmpty()) {
                            canMoveInto = true;
                        } else if(cubeList.size() >= world.MAXIMUM_4D) {
                            canMoveInto = false;
                        } else if(twoAbovePos > Short.MAX_VALUE*world.size) {
                            canMoveInto = false;
                        } else {
                            canMoveInto = true;
                            for(Cube cube : cubeList) {
                                if(cube.opaque) {
                                    canMoveInto = false;
                                    break;
                                }
                            }
                        }
                    }

                    if(canMoveInto) {
                        return twoAbovePos;
                    }
                    return input;
                });
    }
}
