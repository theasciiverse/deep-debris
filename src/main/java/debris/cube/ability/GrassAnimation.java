package debris.cube.ability;

import debris.cube.LocalEvent;

public class GrassAnimation extends Ability {
    public GrassAnimation() {
        super("grass_animation", LocalEvent.AfterThisChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.tile = caster.getHealth() < caster.getMaxHealth()/2.0 ? "\u209D" : "ʬ";
                    return input;
                });
        special = true;
    }
}
