package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.CubeRegistry;
import debris.cube.LocalEvent;
import debris.world.CreationType;
import it.unimi.dsi.fastutil.ints.IntList;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class AsteroidDeposit extends Ability {
    public AsteroidDeposit() {
        super("asteroid_deposit", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPosAbove = world.getCubePos(caster)+world.area;
                    final IntList adj = AbilityMethods.getAllAdjacentPositions(worldPosAbove, world);
                    Cube[] applicable =
                            CubeRegistry.getRegistry().getRegistryItems().stream().filter(
                                    c -> c.category == CubeCategory.TERRAIN && c.baseWeight > 0).toArray(Cube[]::new);

                    byte created = 0;
                    short att = 0;
                    List<Cube> cubeList;
                    int adjRand;
                    int adjPos;
                    while(created < 6 && att < 100) {
                        adjRand = world.rand.nextInt(adj.size());
                        adjPos = adj.getInt(adjRand);
                        cubeList = world.cubes.get(adj.getInt(adjRand));
                        if(cubeList == null || cubeList.isEmpty() || cubeList.stream().noneMatch(c -> c.opaque)) {
                            try {
                                world.createCube(applicable[world.rand.nextInt(applicable.length)].getClass().getDeclaredConstructor().newInstance(),
                                        adjPos, false, caster, CreationType.CUBE);
                            } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                    NoSuchMethodException e) {
                                throw new RuntimeException(e);
                            }
                            created++;
                        } else {att++;}
                    }
                    return input;
                });
    }
}
