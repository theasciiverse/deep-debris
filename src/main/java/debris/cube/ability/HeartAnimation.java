package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class HeartAnimation extends Ability {
    public HeartAnimation() {
        super("heart_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        if(caster.tile.equals("♥")) {
                            caster.tile = "❤";
                        } else {
                            caster.tile = "♥";
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, (double)(Game.second/5)}; //Ticker and threshold respectively.
    }
}
