package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.CubeRegistry;
import debris.world.CreationType;
import debris.world.event.WorldEvent;
import org.apache.logging.log4j.LogManager;
import java.util.Arrays;

public class WorldInvasion extends Ability {
    public WorldInvasion() {
        super("world_invasion", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(ability.hiddenData[0] == -1) {
                        Cube[] applicable =
                                CubeRegistry.getRegistry().getRegistryItems().stream().filter(
                                        c -> (c.category == CubeCategory.FEATURE && c.baseWeight > 19)).toArray(Cube[]::new);
                        Cube toCreate;
                        if(applicable.length > 0) {
                            toCreate = applicable[world.rand.nextInt(applicable.length)];
                            ability.hiddenData = toCreate.id.chars().asDoubleStream().toArray();
                        }
                    } else if(eventCube.category == CubeCategory.FEATURE && input == 1) {
                        String id = String.join("",
                                Arrays.stream(ability.hiddenData).mapToObj(d -> (char)d+"").toArray(String[]::new));
                        Cube newCube = CubeRegistry.getRegistry().fromId(id);

                        if(newCube == null) {
                            LogManager.getRootLogger().warn(
                                    "World Invasion ordeal attempted to spawn cube, but the cube is null. Most likely, the id `{}` is invalid!",
                                    id);
                            return input;
                        }

                        //Get random valid position
                        short randX = (short)world.rand.nextInt(world.size);
                        short randY = (short)world.rand.nextInt(world.size);
                        short validZ = (short)(Math.min(Short.MAX_VALUE, world.findHighestZOfXY(randX, randY, true)+1));

                        world.createCube(newCube, world.toMap(randX, randY, validZ), false, caster, CreationType.WORLD, false);
                    }
                    return input;
                });
        this.hiddenData = new double[]{-1};
        this.special = true;
    }


}
