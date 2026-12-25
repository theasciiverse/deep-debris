package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.CubeRegistry;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class WorldRain extends Ability {
    public WorldRain() {
        super("world_rain", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {

                short randX = (short)world.rand.nextInt(world.size);
                short randY = (short)world.rand.nextInt(world.size);
                short layerZ = (short)(world.findHighestZ(false)+1);
                Cube[] applicable = CubeRegistry.getRegistry().getRegistryItems().stream().filter(
                        c -> (c.baseWeight>-12 && (c.category == CubeCategory.TOKEN || c.category == CubeCategory.TERRAIN || c.category == CubeCategory.FEATURE)
                                && AbilityMethods.isAbilityContainedInCube("liquid", c))).toArray(Cube[]::new);
                Cube toCreate = null;
                if(applicable.length > 0) {
                    toCreate = applicable[world.rand.nextInt(applicable.length)];
                }

                if(toCreate != null) {
                    world.createCube(toCreate, randX, randY, layerZ, false, caster, CreationType.WORLD);
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*6};
        special = true;
    }

    public WorldRain setTicksUntilRain(short ticksUntilRain) {
        customData[1] = ticksUntilRain;
        return this;
    }
}
