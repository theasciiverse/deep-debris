package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class AsteroidBlast extends Ability {
    public AsteroidBlast() {
        super("asteroid_blast", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPosBelow = world.getCubePos(caster)-world.area;
                    for(List<Cube> adjCubeList : AbilityMethods.getCardinalCubes(worldPosBelow, world)) {
                        if(adjCubeList != null && !adjCubeList.isEmpty()) {
                            for(Cube adj : new ArrayList<>(adjCubeList)) {
                                adj.damage(3, caster, false);
                                if(world.canMoveInto(adj.x, adj.y, (short)(adj.z+2))) {
                                    if(adj.living) {
                                        world.setCubePosition(adj, adj.x, adj.y, (short)(adj.z+2), false, caster);
                                    }
                                } else {break;}
                            }
                        }
                    }

                    return input;
                });
    }
}
