package debris.cube.ability;

import debris.cube.LocalEvent;


public class Splintering extends Ability {
    public Splintering() {
        super("splintering", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster == culprit) {return input;}

                    culprit.addAbility(new Splinter().setSplinter(ability.customData[0]), caster, false);
                    return input;
                });
        customData = new double[]{2};
        stacking = true;
    }

    public Splintering setSplinters(int splinters) {
        customData[0] = splinters;
        return this;
    }
}
