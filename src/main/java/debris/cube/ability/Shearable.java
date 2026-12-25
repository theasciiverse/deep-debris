package debris.cube.ability;

import debris.cube.LocalEvent;

public class Shearable extends Ability {
    public Shearable() {
        super("shearable", LocalEvent.AfterThisDamages, (caster, culprit, eventCube, world, ability, input) -> {
            if(input > 0 && caster.getHealth()+input == caster.getMaxHealth()) {
                culprit.fragments[0] += (int)ability.customData[0];
            }
            return input;
        });
        customData = new double[]{1};
    }

    public Shearable setReward(int reward) {
        customData[0] = reward;
        return this;
    }
}
