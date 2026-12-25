package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Vacuum extends Ability {
    public Vacuum() {
        super("vacuum", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            int worldPos = world.toMap(caster.x, caster.y, caster.z);
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1] && world.cubes.get(worldPos).size() < 10) { //Every ten
                // seconds, suck all eight horizontally-adjacent cubes into it.
                List<Cube>[] adj = AbilityMethods.getHorizontallyAdjacentCubes(worldPos, world);
                for(Cube cube : AbilityMethods.extractCubesFromListArray(adj)) {
                    if(cube != null) {
                        world.setCubePosition(cube, worldPos, false, caster);
                    }
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*10};
    }
}
