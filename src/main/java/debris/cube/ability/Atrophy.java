package debris.cube.ability;

import debris.cube.LocalEvent;

public class Atrophy extends Ability {
    public Atrophy() {
        super("atrophy", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0] -= 1;
                    ability.customData[0] = Math.round(ability.customData[0]);

                    if(ability.customData[0] <= 0) { //If no stacks remain, remove this.
                        caster.removeAbility(ability, caster, false);
                    }
                    return input-(ability.customData[0]+1);
                });
        customData = new double[]{1};
        stacking = true;
        playerMayRemove = false;
    }

    public Atrophy setWeakness(double weakness) {
        customData[0] = weakness;
        return this;
    }
}
