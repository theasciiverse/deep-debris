package debris.cube.ability;

import debris.world.event.WorldEvent;

public class Antigrav extends Ability {
    public Antigrav() {
        super("antigrav", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Ability potentialHoverGravity = AbilityMethods.findAbilityInCube("hover_gravity", eventCube);
                    if(potentialHoverGravity != null && potentialHoverGravity.customData[0] > 0) {
                        eventCube.addAbility(new Weight(), caster, false);
                    }
                    return input;
                });
    }
}
