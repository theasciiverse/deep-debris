package debris.cube.ability;

import debris.cube.LocalEvent;

public class Thick extends Ability {
    public Thick() {
        super("thick", LocalEvent.BeforeCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int passerPos = world.getCubePos(eventCube);
                    if(casterPos == passerPos) {
                        world.killCube(eventCube, caster, false);
                    }
                    return passerPos;
                });
        addComplement(new ThickComplement());
    }
}
