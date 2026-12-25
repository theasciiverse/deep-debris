package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.CosmicRay;
import debris.world.CreationType;
import debris.world.World;
import debris.world.event.WorldEvent;

import java.util.List;

public class SolarWind extends Ability {
    public SolarWind() {
        super("solar_wind", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                int casterPos = world.getCubePos(caster);
                List<Cube> here = world.cubes.get(casterPos);
                if(here == null || here.isEmpty()) {return input;}
                if(here.size() < world.MAXIMUM_4D) {
                    SolarWind solarWind = ((SolarWind)ability);
                    solarWind.makeRay(world);
                    //Do Charge things.
                    String charge = "Charge";
                    double formerCharge = caster.customData.getDouble(charge);
                    if(formerCharge >= 1) {
                        caster.customData.put(charge, formerCharge-1);
                        for(int i = 0; i < ability.customData[2]; i++) {
                            solarWind.makeRay(world);
                        }
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second*3, 2, 3};
        addComplement(new Wirable().setCapacity(customData[2]));
    }

    private void makeRay(World world) {
        world.createCube(new CosmicRay(), world.getCubePos(cubeCaster), false, cubeCaster, CreationType.CUBE);
    }

    public SolarWind setTicksUntilSpawn(short ticksUntilSpawn) {
        customData[1] = ticksUntilSpawn;
        return this;
    }

    public SolarWind setExtraPerCapacity(short extraPerCapacity) {
        customData[2] = extraPerCapacity;
        return this;
    }

    public SolarWind setCapacity(short capacity) {
        customData[3] = capacity;
        return this;
    }
}
