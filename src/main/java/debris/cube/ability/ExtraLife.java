package debris.cube.ability;

import debris.cube.LocalEvent;

public class ExtraLife extends Ability {
    public ExtraLife() {
        super("extra_life", LocalEvent.BeforeThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]--;
            if(ability.customData[0] > -1) {
                caster.heal(Math.abs(caster.getHealth())+caster.getMaxHealth(), caster, false);
                if(ability.customData[0] < 1) {
                    caster.removeAbility(ability, caster, false);
                }
                return 0;
            } else {
                caster.removeAbility(ability, caster, false);
                return input;
            }
        });
        customData = new double[]{1};
        stacking = true;
        common = true;
    }

    public ExtraLife setLives(short lives) {
        customData[0] = lives;
        return this;
    }
}
