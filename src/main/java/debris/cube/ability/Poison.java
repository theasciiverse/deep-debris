package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Poison extends Ability {
    public Poison() {
        super("poison", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1] += ability.customData[0];
                    if(ability.customData[1] >= Game.second*60) {
                        int poison = Math.max(1, (int)ability.customData[1]/(Game.second*60)); //Poison by however
                        // many times we trigger poison this tick. Used if poison is extremely high.
                        ability.customData[1] -= poison*Game.second*60; //Subtract ticking by however many times we
                        // poisoned, times the ticks normally required to do so.

                        ability.customData[1] = Math.round(ability.customData[1]);

                        caster.damage(poison, caster, false);
                        ability.customData[0] -= poison;
                        if(ability.customData[0] <= 0) { //If no stacks remain, remove this.
                            caster.removeAbility(ability, caster, false);
                        }
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second*60};
        stacking = true;
        playerMayRemove = false;
        common = true;
    }

    public Poison setPoison(double poison) {
        customData[0] = poison;
        return this;
    }
}
