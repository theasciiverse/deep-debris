package debris.cube.ability;

import debris.cube.LocalEvent;

public class SoapAbility extends Ability {
    public SoapAbility() {
        super("soap", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(AbilityMethods.isAbilityContainedInCube("liquid", eventCube)) {
                        Ability currentSoapy = AbilityMethods.findAbilityInCube("soapy", eventCube);
                        if(currentSoapy == null || currentSoapy.customData[0] < ability.customData[0]) {
                            eventCube.addAbility(new Soapy(), caster, false);
                        }
                    }
                    return input;
                });
        customData = new double[]{1}; //Defines maximum stack.
    }

    public SoapAbility setMaxStack(double maxStack) {
        customData[0] = maxStack;
        return this;
    }
}
