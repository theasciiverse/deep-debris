package debris.cube.ability;

import debris.cube.LocalEvent;

public class Toxic extends Ability {
    public Toxic() {
        super("toxic", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        eventCube.addAbility(new Poison().setPoison(ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
        common = true;
    }

    public Toxic setToxins(double toxins) {
        customData[0] = toxins;
        return this;
    }
}
