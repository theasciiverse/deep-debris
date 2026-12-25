package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Phase extends Ability {
    public Phase() {
        super("phase", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        caster.opaque = caster.getHealth() < caster.getMaxHealth();
                    }
                    return input;
                });
        customData = new double[]{0, (double)Game.second/5};
    }

    public Phase setTicksUntilCheck(short ticksUntilCheck) {
        customData[1] = ticksUntilCheck;
        return this;
    }
}
