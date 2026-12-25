package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Waver extends Ability {
    public Waver() {
        super("waver", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                caster.opaque = !caster.opaque;
            }
            return input;
        });
        customData = new double[]{0, Game.second*10}; //Ticker, time threshold.
    }

    public Waver setTimer(short timer) {
        customData[1] = timer;
        return this;
    }
}
