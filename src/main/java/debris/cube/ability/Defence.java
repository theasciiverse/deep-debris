package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Defence extends Ability {
    public Defence() {
        super("defence", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++; //Increment timer.
            if(ability.customData[1] > ability.customData[2]) {
                ability.customData[1] = 0; //Reset timer.
                int armour = (int)ability.customData[0];

                //Add armour if the entity isn't already up to the threshold.
                Armour currentArmour = (Armour)AbilityMethods.findAbilityInCube("armour", caster);
                if(currentArmour == null) { //Entity does not have armour.
                    caster.addAbility(new Armour().setArmour(armour), caster, false);
                } else if(currentArmour.customData[0] < armour) { //Entity has armour but less than recovered.
                    currentArmour.customData[0] = armour;
                }
            }
            return input;
        });
        customData = new double[]{2, 0, Game.second*5};
        addComplement(new StanceBreak()); //Breaks all armour on attack.
    }

    public Defence setArmour(double armour) {
        customData[0] = armour;
        return this;
    }

    public Defence setArmourRecoveryDelay(double delay) {
        customData[2] = delay;
        return this;
    }
}
