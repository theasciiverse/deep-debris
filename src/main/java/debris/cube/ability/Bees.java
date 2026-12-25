package debris.cube.ability;

import debris.Game;
import debris.cube.content.Bee;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntList;

public class Bees extends Ability {
    public Bees() {
        super("bees", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                //Movable directions.
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                for(int adj : IntList.of(cPos-world.size*world.size, cPos+world.area)) {
                    if(world.canMoveInto(adj)) {
                        world.createCube(new Bee(), adj, false, caster, CreationType.CUBE);
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*2};
    }
}
