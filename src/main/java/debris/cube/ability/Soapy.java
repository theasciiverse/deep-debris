package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

public class Soapy extends Ability {
    public Soapy() {
        super("soapy", LocalEvent.AfterCubeEntersThis, (caster, culprit, eventCube, world, ability, input) -> {
            Soapy thisAbility = (Soapy)ability;
            boolean washed;

            Ability w = AbilityMethods.findAbilityInCube("withering", eventCube);
            washed = thisAbility.wash(w, eventCube);
            Ability p = AbilityMethods.findAbilityInCube("poison", eventCube);
            washed = washed || thisAbility.wash(p, eventCube);

            if(washed) {caster.removeAbility(ability, caster, false);}

            return input;
        });
        customData = new double[]{1};
        stacking = true;
    }

    private boolean wash(Ability toWash, Cube target) {
        if(toWash == null) {return false;}

        toWash.customData[0]-=customData[0];
        if(toWash.customData[0] <= 0) {
            target.removeAbility(toWash, cubeCaster, false);
        }
        return true;
    }
}
