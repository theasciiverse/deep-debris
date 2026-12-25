package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class AssassinateAbility extends Ability {
    public AssassinateAbility() {
        super("assassinate", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(below != null && !below.isEmpty()) {world.killCube(below.get(below.size()-1), caster, true);}
                    return input;
                });
    }
}
