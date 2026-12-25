package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Healing extends Ability {
    public Healing() {
        super("healing", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1] += ability.customData[0];
            if(ability.customData[1] > Game.second*60) {
                double healing = Math.max(1, ability.customData[1]/(int)ability.customData[2]);
                ability.customData[1] -= healing*(int)(ability.customData[2]); //Subtract ticking by however many times we
                // healed, times the ticks normally required to do so.

                ability.customData[1] = Math.round(ability.customData[1]);
                healing = Math.floor(healing);
                healing = Math.round(healing);

                caster.heal(healing, caster, false);
                ability.customData[0] -= healing;
                if(ability.customData[0] <= 0) {
                    caster.removeAbility(ability, caster, false);
                }
            }
            return input;
        });
        customData = new double[]{1, 0, Game.second*60};
        stacking = true;
        playerMayRemove = false;
    }

    public Healing setHealing(double healing) {
        customData[0] = healing;
        return this;
    }
}
