package debris.cube.ability;

import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Suspend extends Ability {
    public Suspend() {
        super("suspend", WorldEvent.BeforeCubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int eventCubePos = world.getCubePos(eventCube);
                    if(eventCube != caster && input != 3 && eventCubePos/world.area == world.getCubePos(caster)/world.area) {
                        int abovePos = eventCubePos+world.area*(int)ability.customData[0];

                        boolean canMoveInto;
                        List<Cube> cubeListOriginal = world.cubes.get(abovePos);
                        if(cubeListOriginal == null || cubeListOriginal.isEmpty()) {
                            canMoveInto = true;
                        } else {
                            List<Cube> cubeList = new ArrayList<>(cubeListOriginal);
                            cubeList.remove(eventCube); //Remove the cube in question to prevent it from being detected as an obstruction to itself.

                            if(cubeList.isEmpty()) {
                                canMoveInto = true;
                            } else if(cubeList.size() >= world.MAXIMUM_4D) {
                                canMoveInto = false;
                            } else if(abovePos > Short.MAX_VALUE*world.size) {
                                canMoveInto = false;
                            } else {
                                canMoveInto = true;
                            }
                        }

                        if(canMoveInto) {
                            eventCube.z += (short)ability.customData[0];
                        }
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Suspend setPropel(double propel) {
        customData[0] = propel;
        return this;
    }
}
