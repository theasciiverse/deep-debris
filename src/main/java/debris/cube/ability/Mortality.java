package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Mortality extends Ability {
    public Mortality() {
        super("mortality", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;
                        world.killCube(caster, caster, false);
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*30};
        common = true;
    }

    public Mortality setLifespan(short ticks) {
        customData[1] = ticks;
        return this;
    }
}
