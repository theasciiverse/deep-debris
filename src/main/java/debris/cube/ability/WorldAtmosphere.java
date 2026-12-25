package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Cloud;
import debris.cube.content.Particle;
import debris.world.CreationType;
import debris.world.World;
import debris.world.event.WorldEvent;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;

public class WorldAtmosphere extends Ability {
    public WorldAtmosphere() {
        super("world_atmosphere", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                short randX = (short)world.rand.nextInt(world.size);
                short randY = (short)world.rand.nextInt(world.size);

                Cube layerZ = ((WorldAtmosphere)ability).findHighestCubeOfXYCheckParticles(world, randX, randY);
                if(layerZ instanceof Particle) {return input;}
                short highestZ = 0;
                if(layerZ != null) {highestZ = (short)(layerZ.z+1);}

                world.createCube(world.rand.nextInt(10) > 0 ? new Particle() : new Cloud(),
                        randX, randY, highestZ, false, caster, CreationType.WORLD);
            }
            return input;
        });
        customData = new double[]{0, Game.second};
        special = true;
    }

    public WorldAtmosphere setTicksUntilRain(short ticksUntilRain) {
        customData[1] = ticksUntilRain;
        return this;
    }

    public @Nullable Cube findHighestCubeOfXYCheckParticles(World world, short x, short y) {
        Cube highest = null;
        int height = 32768*world.area;
        int testPos;
        List<Cube> testForParticleCubes;
        final Cube[] failParticle = new Cube[1];
        while(height>Short.MIN_VALUE*world.area) {
            testPos = height+y*world.size+x;
            testForParticleCubes = world.cubes.get(testPos);
            if(testForParticleCubes != null && !testForParticleCubes.isEmpty() && world.cubes.get(testPos).stream().anyMatch(c -> {
                if(c instanceof Particle || c instanceof Cloud) {
                    failParticle[0] = c;
                    return true;
                }
                return false;
            })) {return failParticle[0];}

            if(world.isPositionEmpty(testPos) || world.canMoveInto(testPos)) {
                height -= world.area;
            } else {
                highest = world.cubes.get(testPos).get(0);
                break;
            }
        }
        return highest;
    }
}
