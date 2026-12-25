package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Withering extends Ability {
    public Withering() {
        super("withering", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1] += ability.customData[0];
                    if(ability.customData[1] > Game.second*60) {
                        int poison = Math.max(1, (int)ability.customData[1]/(Game.second*60)); //Damage by however
                        // many times we trigger wither this tick. Used if wither is extremely high.
                        ability.customData[1] -= poison*Game.second*60; //Subtract ticking by however many times we
                        // damaged, times the ticks normally required to do so.

                        ability.customData[1] = Math.round(ability.customData[1]);

                        caster.damage(poison, caster, false);
                        ability.customData[3]++;
                        if(ability.customData[3] == ability.customData[0]) {
                            ability.customData[0] -= 1;
                            ability.customData[3] = 0;
                            if(ability.customData[0] <= 0) {
                                caster.removeAbility(ability, caster, false);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second*60, 0}; //Withering stack, ticker, ticker threshold, withering iteration
        stacking = true;
        playerMayRemove = false;
        common = true;
    }

    public Withering setWither(double wither) {
        customData[0] = wither;
        return this;
    }
}
