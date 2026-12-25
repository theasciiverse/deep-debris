package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

import java.lang.reflect.InvocationTargetException;

public class WorldTerrain extends Ability {
    public WorldTerrain() {
        super("world_terrain", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.category == CubeCategory.TERRAIN && input == 1) {
                        try {
                            Cube newCube = eventCube.getClass().getDeclaredConstructor().newInstance();

                            //Get random valid position
                            short randX = (short)world.rand.nextInt(world.size);
                            short randY = (short)world.rand.nextInt(world.size);
                            short validZ = (short)(Math.min(Short.MAX_VALUE, world.findHighestZOfXY(randX, randY, true)+1));

                            world.createCube(newCube, world.toMap(randX, randY, validZ), false, caster, CreationType.WORLD, false);
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    return input;
                });
        this.special = true;
    }
}
