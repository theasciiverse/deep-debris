package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Prone extends Ability {
    public Prone() {
        super("prone", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] > ability.customData[1]) {
                ability.customData[0] = 0; //Reset timer.

                //Resolve ability.
                caster.removeAbility(ability, caster, false);
            }
            return input;
        });
        customData = new double[]{0, Game.second*20};
        addComplement(new Immobile());
        playerMayRemove = false;
    }

    public Prone setDuration(int duration) {
        customData[1] = duration;
        return this;
    }
}
