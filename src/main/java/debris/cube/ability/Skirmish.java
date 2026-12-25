package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.ArrayList;
import java.util.List;

public class Skirmish extends Ability {
    public Skirmish() {
        super("skirmish", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;

            if(ability.customData[0] >= ability.customData[1]) { //Every time tick threshold is reached.
                RestorableUniformRandomProvider rand = world.rand;
                int newX = caster.x;
                int newY = caster.y;
                int newZ = caster.z;

                if(ability.hiddenData[0] == 0) {
                    //Get new cardinal position to start moving into.
                    int roulette = -1;
                    int att = 0;
                    while(att < 50 && (roulette == -1 || !world.canMoveInto((short)(newX), (short)(newY), (short)(newZ)))) {
                        att++;
                        ability.hiddenData[1] = 0;
                        ability.hiddenData[2] = 0;
                        newX = caster.x;
                        newY = caster.y;

                         roulette = rand.nextInt(4);

                        if(roulette == 0) {
                            ability.hiddenData[1]=-1;
                            newX = (int)(caster.x+ability.hiddenData[1]);
                        } else if(roulette == 1) {
                            ability.hiddenData[1]=1;
                            newX = (int)(caster.x+ability.hiddenData[1]);
                        } else if(roulette == 2) {
                            ability.hiddenData[2]=-1;
                            newY = (int)(caster.y+ability.hiddenData[2]);
                        } else if(roulette == 3) {
                            ability.hiddenData[2]=1;
                            newY = (int)(caster.y+ability.hiddenData[2]);
                        }
                    }

                    ability.hiddenData[0] = 1;
                } else { //HiddenData is 1.
                    newX = (short)(newX + ability.hiddenData[1]);
                    newY = (short)(newY + ability.hiddenData[2]);
                    if(world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) { //Continue moving.
                        world.setCubePosition(caster, (short)(newX), (short)(newY), (short)(newZ), false, caster);

                        newX = (short)(newX + ability.hiddenData[1]);
                        newY = (short)(newY + ability.hiddenData[2]);
                        if(!world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) {
                            //If the tile after this move is invalid for move, finish movement and reset to move somewhere else.
                            ability.hiddenData[0] = 0;

                            if(world.isXYZValid((short)newX, (short)newY, newZ)) { //Damage cubes in target direction if valid.
                                int targetPos = world.toMap((short)(newX), (short)(newY), (short)newZ);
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
                        }
                    } else {
                        ability.hiddenData[0] = 0;
                    }
                }

                ability.customData[0] = 0;
            }
            return input;
        });
        hiddenData = new double[]{0, 0, 0}; //In-movement boolean, xInc, yInc.
        customData = new double[]{0, Game.second, 3}; //Start tick, tick threshold, damage.
    }

    public Skirmish setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }

    public Skirmish setDamage(double damage) {
        customData[2] = damage;
        return this;
    }
}
