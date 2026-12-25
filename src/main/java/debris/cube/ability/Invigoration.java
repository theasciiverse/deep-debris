package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Invigoration extends Ability {
    public Invigoration() {
        super("invigoration", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++; //Increment timer.
            if(ability.customData[1] > ability.customData[2]) {
                ability.customData[1] = 0; //Reset timer.

                caster.changeMaxHealth(1, caster, false);
                caster.heal(1, caster, false);
                ability.customData[0]--; //Decrement stack.
                if(ability.customData[0] <= 0) {
                    caster.removeAbility(ability, caster, false);
                }
            }
            return input;
        });
        customData = new double[]{5, 0, Game.second*60};
    }

    public Invigoration setTotalHealing(double totalHealing) {
        customData[0] = totalHealing;
        return this;
    }

    public Invigoration setRate(double rate) {
        customData[2] = rate;
        return this;
    }
}
