package debris.cube.ability;

import debris.world.event.WorldEvent;

public class PoweredGateAnimation extends Ability {
    public PoweredGateAnimation() {
        super("powered_gate_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster.opaque) {
                        caster.tile = "ᕬ";
                    } else {
                        caster.tile = "ᕱ";
                    }
                    return input;
                });
        special = true;
    }
}
