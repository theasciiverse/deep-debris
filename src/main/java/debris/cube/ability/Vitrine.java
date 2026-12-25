package debris.cube.ability;

import debris.cube.LocalEvent;

public class Vitrine extends Ability {
    public Vitrine() {
        super("vitrine", LocalEvent.BeforeThisDamages, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]--; //Decrement stack.
            if(ability.customData[0] <= 0) {
                caster.removeAbility(ability, caster, false);
            }
            return 1;
        });
        customData = new double[]{1};
        stacking = true;
        common = true; //An ordeal will give this to basically everything.
    }

    public Vitrine setStacks(double stacks) {
        customData[0] = stacks;
        return this;
    }
}
