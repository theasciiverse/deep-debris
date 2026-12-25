package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Brutality extends Ability {
    public Brutality() {
        super("brutality", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++; //Increment timer.
            if(ability.customData[1] > ability.customData[2]) {
                ability.customData[1] = 0; //Reset timer.

                //Decrement stack.
                ability.complements.get(0).customData[0] = --ability.customData[0];
                if(ability.customData[0] <= 0) {
                    caster.removeAbility(ability, caster, false);
                }
            }
            return input;
        });
        customData = new double[]{2, 0, Game.second*30};
        addComplement(new Strength().setStrength(customData[0]));
    }

    public Brutality setStacks(double stacks) {
        customData[0] = stacks;
        complements.get(0).customData[0] = stacks;
        return this;
    }

    public Brutality setDuration(double duration) {
        customData[2] = duration;
        return this;
    }
}
