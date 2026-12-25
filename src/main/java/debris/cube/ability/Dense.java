package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Dense extends Ability {
    public Dense() {
        super("dense", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1] += ability.customData[0]; //Increment timer.
            //Failsafe to ensure armour value is set to stack value.
            ability.complements.get(0).customData[0] = ability.customData[0];
            //The actual ability, assuming threshold is met.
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
        addComplement(new Armour().setArmour(customData[0]));
        stacking = true; //Intentionally an ability which stacks despite multiple values for customData.
    }

    public Dense addStacks(double stacks) {
        customData[0] += stacks;
        complements.get(0).customData[0] += stacks;
        return this;
    }

    public Dense setStacks(double stacks) {
        customData[0] = stacks;
        complements.get(0).customData[0] = stacks;
        return this;
    }

    public Dense setDuration(double duration) {
        customData[2] = duration;
        return this;
    }
}
