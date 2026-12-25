package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.LocalEvent;

import java.util.List;

public class Underground extends Ability {
    public Underground() {
        super("underground", LocalEvent.BeforeThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> destinationList = world.cubes.get((int)input);
                    if(destinationList==null || destinationList.isEmpty()){
                        return world.getCubePos(caster);
                    } else {
                        //Test if there's anything that isn't a terrain or feature there.
                        boolean canMove = true;
                        for(Cube cube : destinationList) {
                            if(cube.category != CubeCategory.TERRAIN && cube.category != CubeCategory.FEATURE) {
                                canMove = false;
                                break;
                            }
                        }
                        if(canMove) {return input;}
                    }
                    return world.getCubePos(caster);
                });
    }
}
