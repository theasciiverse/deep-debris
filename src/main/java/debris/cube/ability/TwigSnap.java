package debris.cube.ability;

import debris.cube.LocalEvent;

public class TwigSnap extends Ability {
    public TwigSnap() {
        super("twig_snap", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        ability.makeAbilitySoundRequest(world);
                    }
                    return input;
                });
        special = true;
    }
}
