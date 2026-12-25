package debris.cube.ability;

import debris.cube.LocalEvent;

public class Pierce extends Ability {
    public Pierce() {
        super("pierce", LocalEvent.BeforeThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Ability targetArmourAbility = AbilityMethods.findAbilityInCube("armour", eventCube);
                    if(targetArmourAbility == null || targetArmourAbility.customData[0] < 1) {return input;}

                    double targetArmourStacks = targetArmourAbility.customData[0];
                    return input + targetArmourStacks;
                });
    }
}
