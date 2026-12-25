package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.ArrayList;
import java.util.List;

public class Splash extends Ability {
    public Splash() {
        super("splash", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);
                    final IntList adj = AbilityMethods.getAllAdjacentPositions(worldPos, world);

                    List<Cube> cubeList;
                    for(int i : adj) {
                        cubeList = world.cubes.get(i);
                        if(cubeList != null && !cubeList.isEmpty()) {
                            for(Cube cube : new ArrayList<>(cubeList)) {
                                if(!AbilityMethods.isAlly(caster, cube)) {
                                    cube.damage(ability.customData[0], caster, false);
                                }
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{1};
    }

    public Splash setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
