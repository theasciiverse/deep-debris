package debris.cube.ability;

import debris.cube.LocalEvent;

public class SheepAnimation extends Ability {
    public SheepAnimation() {
        super("sheep_animation", LocalEvent.AfterThisChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.tile = caster.getHealth() == caster.getMaxHealth() ? "Ӧ" : "ӧ";
                    return input;
                });
        special = true;
    }
}
