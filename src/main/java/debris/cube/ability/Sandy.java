package debris.cube.ability;

import debris.Game;
import debris.cube.content.Sand;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class Sandy extends Ability {
    public Sandy() {
        super("sandy", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int cPos = world.toMap(caster.x, caster.y, caster.z);
                if(world.canMoveInto(cPos)) {
                    world.createCube(new Sand(), cPos, false, caster, CreationType.CUBE);
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*10};
    }

    public Sandy setTicksUntilCreation(short ticksUntilCreation) {
        customData[1] = ticksUntilCreation;
        return this;
    }
}
