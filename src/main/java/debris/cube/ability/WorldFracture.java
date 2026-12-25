package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class WorldFracture extends Ability {
    public WorldFracture() {
        super("world_fracture", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;

                        short targetX = (short)ability.customData[2];
                        short targetY = (short)ability.customData[3];
                        short randomZVisibleToSky = world.findHighestZOfXY(targetX, targetY, false);
                        List<Cube> targetCubeList = new ArrayList<>(world.cubes.get(world.toMap(targetX, targetY, randomZVisibleToSky)));

                        if(targetCubeList.isEmpty()) {return input;}

                        for(Cube cube : targetCubeList) {
                            cube.damage(ability.customData[4], caster, false);
                        }

                    }
                    return input;
                });
        customData = new double[]{0, Game.second*10, 0, 0, 100}; //Start tick, end tick, X, Y, and damage, respectively.
        addComplement(new WorldFractureCoordComplement()); //This sets customData 2 and 3 to be the cube's position during creation.
        special = true;
    }

    public WorldFracture setTicksUntilDamage(short ticksUntilDamage) {
        customData[1] = ticksUntilDamage;
        return this;
    }

    public WorldFracture setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
