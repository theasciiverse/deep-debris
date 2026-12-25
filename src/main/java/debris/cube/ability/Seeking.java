package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.option.KeyList;
import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;

import java.util.List;

public class Seeking extends Ability {
    public Seeking() {
        super("seeking", WorldEvent.AfterKeyPress,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!world.isOfficialPlayer(culprit)) { //Only cares about real players.
                        return input;
                    }

                    Cube player = culprit;
                    if(player==null) {return input;}

                    short x = caster.x;
                    short y = caster.y;
                    short z = caster.z;
                    short pX = player.x;
                    short pY = player.y;
                    short pZ = player.z;
                    double min = ability.customData[0];

                    int distance = Math.abs(pX-x) + Math.abs(pY-y) + Math.abs(pZ-z);
                    if(WorldScreen.atkHeld || distance <= min) {
                        return input; //The seeker is close enough, or it's an attack input.
                    }

                    KeyList keys = Game.getInstance().getSettings().keys;


                    if(input == keys.northKey
                            || input == keys.eastKey
                            || input == keys.southKey
                            || input == keys.westKey
                            || input == keys.northwestKey
                            || input == keys.northeastKey
                            || input == keys.southwestKey
                            || input == keys.southeastKey
                            || input == keys.moveUpKey
                            || input == keys.moveDownKey) {
                        int[] inc = new int[]{0,0,0};

                        if((x < pX-1 || x > pX+1) || (y < pY-1 || y > pY+1) || (z < pZ-1 || z > pZ+1)) {
                            if(x > pX) {
                                inc[0]--;
                            } else if(x < pX) {inc[0]++;}

                            if(y > pY) {
                                inc[1]--;
                            } else if(y < pY) {inc[1]++;}

                            if(z > pZ) {
                                inc[2]--;
                            } else if(z < pZ) {inc[2]++;}
                        } else { //Only move cardinally.
                            if(Math.abs(pX-x)>0) { //Try to increment X.
                                inc[0] = pX-x;
                            } else if(Math.abs(pY-y)>0) { //Try to increment Y.
                                inc[1] = pY-y;
                            } else { //Try to increment Z.
                                inc[2] = pZ-z;
                            }
                        }

                        //Tiles moved be no greater or less than one (failsafe).
                        for(int i = 0; i < inc.length; i++) {
                            inc[i] = Math.min(1,Math.max(-1,inc[i]));
                        }

                        short newX = (short)(x+inc[0]);
                        short newY = (short)(y+inc[1]);
                        short newZ = (short)(z+inc[2]);
                        int newPos = world.toMap(newX, newY, newZ);

                        List<Cube> destinationCubes = world.cubes.get(newPos);
                        if(destinationCubes == null || destinationCubes.isEmpty() || destinationCubes.size() < world.MAXIMUM_4D) {
                            world.setCubePosition(caster, newX, newY, newZ, false, caster);
                        }
                    }
                    return input;
                });
        customData = new double[]{1};
    }

    /**A minimum distance of 1 is default, and causes the seeker to stop cardinally adjacent to the player.*/
    public Seeking setMinDistance(short minDistance) {
        customData[0] = minDistance;
        return this;
    }
}
