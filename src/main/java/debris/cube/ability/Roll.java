package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

public class Roll extends Ability {
    public Roll() {
        super("roll", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int worldPos = world.toMap(caster.x, caster.y, caster.z);
                IntList adj = AbilityMethods.getAllAdjacentPositionsBelow(worldPos, world);

                //Add valid positions to a list.
                final IntList valid = new IntArrayList();
                for(int pos : adj) {
                    if(world.canMoveInto(pos)) {
                        valid.add(pos);
                    }
                }

                //Move sand to random valid position if there is one.
                if(!valid.isEmpty()) {
                    world.setCubePosition(caster, valid.getInt(world.rand.nextInt(valid.size())), false, caster);
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*3};
    }

    public Roll setTicksUntilRoll(short ticks) {
        customData[1] = ticks;
        return this;
    }
}
