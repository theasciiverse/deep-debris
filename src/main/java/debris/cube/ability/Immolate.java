package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Flame;
import debris.world.CreationType;
import it.unimi.dsi.fastutil.ints.IntList;

public class Immolate extends Ability {
    public Immolate() {
        super("immolate", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPosBelow = world.getCubePos(caster)-world.area;
                    final IntList adj = AbilityMethods.getHorizontallyAdjacentPositions(worldPosBelow, world);
                    adj.add(worldPosBelow);

                    for(int adjPos : adj) {
                        world.createCube(new Flame(), adjPos, false, caster, CreationType.CUBE);
                    }
                    return input;
                });
    }
}
