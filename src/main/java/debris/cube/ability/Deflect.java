package debris.cube.ability;

import debris.cube.LocalEvent;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

public class Deflect extends Ability {
    public Deflect() {
        super("deflect", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int above = world.getCubePos(eventCube);
                    IntList cardinals = AbilityMethods.getCardinalPositions(above, world);

                    IntList movableCardinals = new IntArrayList();
                    for(int pos : cardinals) {
                        if(world.canMoveInto(pos)) {
                            movableCardinals.add(pos);
                        }
                    }
                    if(!movableCardinals.isEmpty()) {
                        world.setCubePosition(eventCube, movableCardinals.getInt(world.rand.nextInt(movableCardinals.size())), false, caster);
                    }
                    return input;
                });
    }
}
