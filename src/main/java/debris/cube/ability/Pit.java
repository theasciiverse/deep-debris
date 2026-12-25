package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class Pit extends Ability {
    public Pit() {
        super("pit", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] >= ability.customData[2]) {
                        int casterPos = world.getCubePos(caster);
                        List<Cube> cubeList = world.cubes.get(casterPos);
                        if(cubeList!=null) {
                            int casterPosSize = cubeList.size();
                            int casterAbove = casterPos+world.area;
                            List<Cube> above = world.cubes.get(casterAbove);
                            if(world.cubes.get(casterPos) != null && above != null && !above.isEmpty() && casterPosSize < ability.customData[0]) {
                                world.setCubePosition(above.get(0), casterPos, false, caster);
                            }
                        }
                        ability.customData[1] = 0;
                    }
                    return input;
                });
        customData = new double[]{2, 0, Game.second};
    }

    public Pit setCapacity(byte cap) {
        customData[0] = cap;
        return this;
    }

    public Pit setDelay(short delay) {
        customData[2] = delay;
        return this;
    }
}
