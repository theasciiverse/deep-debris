package debris.cube.ability;

import debris.cube.LocalEvent;

public class Splinter extends Ability {
    public Splinter() {
        super("splinter", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0] -= 1;
                    ability.customData[0] = Math.round(ability.customData[0]);

                    if(ability.customData[0] <= 0) { //If no stacks remain, remove this.
                        caster.removeAbility(ability, caster, false);
                    }
                    //Return customData[0]+1 as it was subtracted earlier.
                    return input+(ability.customData[0]+1);
                });
        customData = new double[]{1};
        stacking = true;
        playerMayRemove = false;
    }

    public Splinter setSplinter(double splinter) {
        customData[0] = splinter;
        return this;
    }
}
