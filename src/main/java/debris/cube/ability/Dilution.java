package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Mercury;
import debris.world.CreationType;

public class Dilution extends Ability {
    public Dilution() {
        super("dilution", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    int att = (int)Math.min(50, input);
                    for(int i = 0; i < att; i++) {
                        world.createCube(new Mercury(), casterPos, false, caster, CreationType.CUBE);
                    }
                    return input;
                });
    }
}
