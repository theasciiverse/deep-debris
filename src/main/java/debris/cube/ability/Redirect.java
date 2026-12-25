package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.List;

public class Redirect extends Ability {
    public Redirect() {
        super("redirect", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int above = world.getCubePos(caster)+world.area;
                    List<Cube> aboveCubes = world.cubes.get(above);
                    if(aboveCubes != null && !aboveCubes.isEmpty()) {
                        aboveCubes = new ArrayList<>(aboveCubes);
                        int rand = world.rand.nextInt(aboveCubes.size());
                        Cube target = aboveCubes.get(rand);

                        target.damage(input, caster, false);
                    } else {
                        return input;
                    }
                    return 0;
                });
    }
}
