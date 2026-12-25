package debris.cube.ability;

import debris.cube.LocalEvent;

public class ElevatorAnimation extends Ability {
    public ElevatorAnimation() {
        super("elevator_animation", LocalEvent.AfterThisMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    if(input > casterPos) {
                        caster.tile = "»";
                    } else {
                        caster.tile = "«";
                    }
                    return input;
                });
        special = true;
    }
}
