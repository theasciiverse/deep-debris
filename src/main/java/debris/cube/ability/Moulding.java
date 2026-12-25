package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Mould;
import debris.world.CreationType;

public class Moulding extends Ability {
    public Moulding() {
        super("moulding", LocalEvent.AfterThisKills,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!eventCube.id.equals("mould")) {
                        world.createCube(new Mould(), eventCube.x, eventCube.y, eventCube.z, false, caster,
                                CreationType.CUBE);
                    }
                    return input;
                });
    }
}
