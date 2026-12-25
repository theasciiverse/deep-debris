package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.List;

public class WorldErosion extends Ability {
    public WorldErosion() {
        super("world_erosion", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        short randX = (short)world.rand.nextInt(world.size);
                        short randY = (short)world.rand.nextInt(world.size);
                        short randomZVisibleToSky = world.findHighestZOfXY(randX, randY, false);
                        List<Cube> targetCubeList = world.cubes.get(world.toMap(randX, randY, randomZVisibleToSky));
                        if(targetCubeList == null || targetCubeList.isEmpty()) {
                            return input;
                        }

                        targetCubeList.get(targetCubeList.size()-1).damage(ability.customData[2], caster, false);
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*7, 2};
        special = true;
    }

    public WorldErosion setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public WorldErosion setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
