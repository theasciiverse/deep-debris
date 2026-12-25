package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Regen extends Ability {
    public Regen() {
        super("regen", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1] += ability.customData[0];
                    if(ability.customData[1] > Game.second*60) {
                        int heal = Math.max(1, (int)ability.customData[1]/(Game.second*60)); //Heal by however many
                        // times we trigger regen this tick. Used if regen is extremely high.
                        ability.customData[1] -= heal*Game.second*60; //Subtract ticking by however many times we
                        // healed, times the ticks normally required to do so.

                        ability.customData[1] = Math.round(ability.customData[1]);

                        caster.heal(heal, caster, false);
                    } else if(ability.customData[0] <= 0) {
                        caster.removeAbility(ability, caster, false);
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second*60};
        stacking = true;
        common = true;
    }

    public Regen setRegen(double regen) {
        customData[0] = regen;
        return this;
    }
}
