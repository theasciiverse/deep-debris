package debris.cube.ability;

import debris.cube.LocalEvent;

public class EngineHydroelectricAnimation extends Ability {
    public EngineHydroelectricAnimation() {
        super("engine_hydroelectric_animation", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Ability parent = ability.parent;
                    if(parent instanceof EngineHydroelectric) {
                        if(parent.hiddenData[0] == 0) {
                            caster.tile = "ᚔ";
                        } else if(parent.hiddenData[0] == 1) {
                            caster.tile = "ᚏ";
                        }
                    }
                    return input;
                });
        this.special = true;
    }

}
