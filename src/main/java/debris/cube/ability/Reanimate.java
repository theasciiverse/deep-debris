package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Skeleton;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

import java.util.List;

public class Reanimate extends Ability {
    public Reanimate() {
        super("reanimate", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++; //Increment timer.
            if(ability.customData[0] >= ability.customData[1]) {
                int casterPos = world.getCubePos(caster);
                List<Cube> cubesHere = world.cubes.get(casterPos);

                if(cubesHere != null && cubesHere.size() < world.MAXIMUM_4D) {
                    world.createCube(new Skeleton(), casterPos, false, caster, CreationType.CUBE);
                    world.killCube(caster, caster, true);
                } else {
                    return input;
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second*10};
    }
}
