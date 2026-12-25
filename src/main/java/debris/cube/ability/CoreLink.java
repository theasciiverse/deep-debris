package debris.cube.ability;

import debris.cube.LocalEvent;

public class CoreLink extends Ability {
    public CoreLink() {
        super("core_link", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster.z<ability.customData[1]) {
                        caster.addAbility(new Strength().setStrength(ability.customData[0]*Math.abs(ability.customData[1]-caster.z)), caster, false);
                        ability.customData[1] = caster.z;
                    }
                    return input;
                });
        customData = new double[]{1, 0}; //Extra strength per depth, lowest depth.
    }

    public CoreLink setExtraStrengthPerDepth(double strengthPerDepth) {
        customData[0] = strengthPerDepth;
        return this;
    }

    public CoreLink setBaseDepth(short baseDepth) {
        customData[1] = baseDepth;
        return this;
    }
}
