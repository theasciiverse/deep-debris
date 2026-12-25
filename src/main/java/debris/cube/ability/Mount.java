package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Mount extends Ability {
    public Mount() {
        super("mount", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Prevent infinite teleports in the same tick?
                    if(ability.hiddenData[0] == world.getTicksElapsed()) {return input;}
                    ability.hiddenData[0] = world.getTicksElapsed(); //Method of preventing infinite teleport

                    List<Cube> originalOldCubes = world.cubes.get((int)input);
                    if(originalOldCubes == null || originalOldCubes.isEmpty()) {return input;}

                    List<Cube> oldCubes = new ArrayList<>(originalOldCubes);
                    for(Cube cube : oldCubes) {
                        if(cube!=caster) {
                            world.setCubePosition(cube, world.toMap(caster.x, caster.y, caster.z), false, caster);
                        }
                    }
                    return input;
                });
        hiddenData = new double[]{-1};
        customData = new double[]{1};
    }
}
