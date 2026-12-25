package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Bones;
import debris.world.CreationType;

public class Undead extends Ability {
    public Undead() {
        super("undead", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int casterPos = world.getCubePos(caster);
                    world.createCube(new Bones(), casterPos, false, caster, CreationType.CUBE);

                    return input;
                });
    }
}
