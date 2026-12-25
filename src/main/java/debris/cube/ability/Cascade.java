package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Apocalypse;
import debris.world.CreationType;

public class Cascade extends Ability {
    public Cascade() {
        super("cascade", LocalEvent.AfterThisKills,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Apocalypse newApoc = new Apocalypse();
                    newApoc.setFragments(new int[]{0, 0, 0, 0, 0, 0});
                    world.createCube(newApoc, eventCube.x, eventCube.y, eventCube.z, false, caster, CreationType.CUBE);

                    return input;
                });
    }
}
