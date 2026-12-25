package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.cube.content.Storm;
import debris.world.CreationType;
import it.unimi.dsi.fastutil.ints.IntList;

import java.util.ArrayList;
import java.util.List;

public class Singe extends Ability {
    public Singe() {
        super("singe", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(ability.customData[0] < 1) {
                        world.killCube(caster, caster, true);
                        return input;
                    }
                    final int worldPos = world.getCubePos(caster);
                    final IntList adj = AbilityMethods.getAllAdjacentPositions(worldPos, world);

                    List<Cube> cubeList;
                    for(int i : adj) {
                        cubeList = world.cubes.get(i);
                        if(cubeList != null && !cubeList.isEmpty()) {
                            boolean hasStorm = false;
                            for(Cube cube : new ArrayList<>(cubeList)) {
                                if(!AbilityMethods.isAlly(caster, cube)) {
                                    if(cube instanceof Storm) {hasStorm = true;}
                                    cube.damage(ability.customData[0], caster, false);
                                }
                            }
                            if(!hasStorm) {
                                Storm newStorm = new Storm();
                                newStorm.setFragments(new int[]{0, 0, 0, 0, 0, 0});
                                newStorm.getAbilities().get(0).customData[0] = ability.customData[0]-2;
                                world.createCube(newStorm, i, false, caster, CreationType.CUBE);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{2};
        this.special = true;
    }

    public Singe setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
