package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Projectile extends Ability {
    public Projectile() {
        super("projectile", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1] && ability.hiddenData[0] == 0) { //Every time tick threshold is reached.
                ability.customData[0] = 0;

                short newX = (short)(caster.x+ability.customData[3]);
                short newY = (short)(caster.y+ability.customData[4]);
                short newZ = (short)(caster.z+ability.customData[5]);

                if(world.canMoveInto(newX, newY, newZ)) { //Continue moving.
                    world.setCubePosition(caster, newX, newY, newZ, false, caster);
                } else {
                    if(world.isXYZValid(newX, newY, newZ)) { //Damage cubes in target direction if valid.
                        int targetPos = world.toMap(newX, newY, newZ);
                        List<Cube> targetCubes = world.cubes.get(targetPos);
                        if(targetCubes != null && !targetCubes.isEmpty()) {
                            targetCubes = new ArrayList<>(targetCubes);
                            for(Cube cube : targetCubes) {
                                if(!AbilityMethods.isAlly(caster, cube)) {
                                    cube.damage(ability.customData[2], caster, false);
                                }
                            }
                        }
                    }
                    //Kill the projectile as it has done its job.
                    ability.hiddenData[0] = 1;
                    world.killCube(caster, caster, false);
                }
            }
            return input;
        });
        //noinspection IntegerDivisionInFloatingPointContext
        customData = new double[]{0, Game.second/4, 3, 0, 0, 0}; //Start tick, tick threshold, damage, xInc, yInc, zInc.
        hiddenData = new double[]{0}; //Boolean representing if the action was completed, so death is actually death (and Facilitator won't explode).
    }

    public Projectile setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }

    public Projectile setDamage(double damage) {
        customData[2] = damage;
        return this;
    }

    public Projectile setXIncrement(int xInc) {
        customData[3] = xInc;
        return this;
    }

    public Projectile setYIncrement(int yInc) {
        customData[4] = yInc;
        return this;
    }

    public Projectile setZIncrement(int zInc) {
        customData[5] = zInc;
        return this;
    }
}
