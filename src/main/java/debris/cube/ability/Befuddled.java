package debris.cube.ability;

import debris.cube.LocalEvent;

public class Befuddled extends Ability {
    public Befuddled() {
        super("befuddled", LocalEvent.BeforeThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]--;
                    if(ability.customData[0] > -1) {
                        int[] newCoords = Mobile.calculateMobileMovement(world, caster);
                        input = world.toMap((short)newCoords[0], (short)newCoords[1], (short)newCoords[2]);
                    } else {
                        caster.removeAbility(ability, caster, false);
                    }
                    return input;
                });
        customData = new double[]{15};
        stacking = true;
        playerMayRemove = false;
    }

    public Befuddled setCharges(int charges) {
        customData[0] = charges;
        return this;
    }
}
