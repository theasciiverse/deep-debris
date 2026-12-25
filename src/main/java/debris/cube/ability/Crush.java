package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Crush extends Ability {
    public Crush() {
        super("crush", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(ability.hiddenData == null) {
                        ability.hiddenData = new double[]{0};
                    }
                    if(caster.z < world.toCoords((int)input)[2]) { //If new position is at a lower elevation.
                        ability.hiddenData[0]++;
                    }
                    int below = world.getCubePos(caster)-world.area;
                    if(world.cubes.get(below) == null) {return input;}
                    List<Cube> belowCubes = new ArrayList<>(world.cubes.get(below));
                    if(!world.canMoveInto(below)) { //If cannot move into the position below, deal damage instead.
                        for(Cube cube : belowCubes) {
                            if(!AbilityMethods.isAlly(caster, cube)) {
                                cube.damage(ability.hiddenData[0], caster, false);
                            }
                        }
                        ability.hiddenData[0] = 0;
                    }
                    return input;
                });
    }
}
