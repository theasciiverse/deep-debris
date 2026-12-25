package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Burrow extends Ability {
    public Burrow() {
        super("burrow", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        int casterPos = world.getCubePos(caster);
                        List<Cube> cubesHere = world.cubes.get(casterPos);
                        if(cubesHere != null && cubesHere.stream().noneMatch(cube ->
                                cube.opaque && !cube.equals(caster))) {
                            List<Cube> cubesBelow = world.cubes.get(casterPos-world.area);
                            if(cubesBelow == null || cubesBelow.isEmpty() || cubesBelow.size() < world.MAXIMUM_4D) {
                                world.setCubePosition(caster, casterPos-world.area, false, caster);
                            }
                        }



                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, Game.second};
    }

    public Burrow setTicksUntilBurrow(short ticksUntilBurrow) {
        customData[1] = ticksUntilBurrow;
        return this;
    }
}
