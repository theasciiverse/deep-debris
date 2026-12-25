package debris.cube.ability;

import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Pedestal extends Ability {
    public Pedestal() {
        super("pedestal", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        int area = world.area;
                        List<Cube> abovePosCubesOriginal = world.cubes.get(world.getCubePos(caster)+area);
                        if(abovePosCubesOriginal == null || abovePosCubesOriginal.isEmpty()) {return input;}
                        List<Cube> abovePosCubes = new ArrayList<>(abovePosCubesOriginal);

                        int twoAbovePos = world.getCubePos(caster)+area*2;

                        for(Cube cube : abovePosCubes) {
                            if(world.canMoveInto(twoAbovePos)) {
                                world.setCubePosition(cube, twoAbovePos, false, caster);
                            } else {break;}
                        }

                    }
                    return input;
                });
        customData = new double[]{0, 5};
    }

    public Pedestal setDelay(short delay) {
        customData[1] = delay;
        return this;
    }
}
