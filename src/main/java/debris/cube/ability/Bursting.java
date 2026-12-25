package debris.cube.ability;

import debris.Game;
import debris.cube.LocalEvent;

public class Bursting extends Ability {
    public Bursting() {
        super("bursting", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster != culprit) {
                        caster.addAbility(new Withering()
                                .setWither(ability.customData[0]), caster, false);
                        caster.addAbility(new Melee()
                                .setDamage(ability.customData[1])
                                .setTicksUntilDamage((short)ability.customData[2]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{10, 1, Game.second*3};
    }

    public Bursting setWither(double wither) {
        customData[0] = wither;
        return this;
    }

    public Bursting setMeleeDamage(double meleeDamage) {
        customData[1] = meleeDamage;
        return this;
    }

    public Bursting setMeleeRate(double ticksUntilMelee) {
        customData[2] = ticksUntilMelee;
        return this;
    }
}
