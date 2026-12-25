package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.content.Player;
import debris.world.event.WorldEvent;

import java.util.List;

public class WorldWarping extends Ability {
    public WorldWarping() {
        super("world_warping", WorldEvent.AfterCubeMoves,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Player> players = world.allPlayers();
                    Cube tether = world.playerTether;
                    if(world.rand.nextInt((int)ability.customData[0]) == 0 && !world.isOfficialPlayer(eventCube) && eventCube != tether) {
                        ability.hiddenData[1]++;
                        if(ability.hiddenData[0] != world.getTicksElapsed() || ability.hiddenData[1] > 0) {
                            ability.hiddenData[0] = world.getTicksElapsed(); //Method of preventing infinite teleport
                            // recursion by allowing only one teleport per tick.
                            ability.hiddenData[1] = Math.max(0, ability.hiddenData[1]-1);

                            short att = 0;
                            short tpX = (short)world.rand.nextInt(world.size);
                            short tpY = (short)world.rand.nextInt(world.size);
                            short tpZ;
                            int tpPos = 0; //The position of attempted teleport.
                            List<Cube> tpBelow; //The list of cubes below the tpPos.
                            int highest = world.findHighestZOfXY(tpX, tpY, false);
                            boolean invalid = true;
                            while(invalid && att < 500) {
                                tpZ = (short)world.rand.nextInt(world.lowestLayer+1, highest+2);
                                tpPos = world.toMap(tpX, tpY, tpZ);
                                tpBelow = world.cubes.get(tpPos-(world.area));

                                for(Player player : players) {
                                    if((tpZ > player.z+1 || tpZ < player.z-1)
                                            && (tether == null
                                            || (tpZ > tether.z+1 || tpZ < tether.z-1))
                                            && world.isPositionEmpty(tpPos)
                                            && tpBelow != null && !tpBelow.isEmpty()) {
                                        invalid = false;
                                    } else {
                                        att++;
                                        break;
                                    }
                                }
                            }
                            if(invalid) {tpPos = world.getCubePos(caster);}
                            world.setCubePosition(eventCube, tpPos, false, caster);
                        }
                    }
                    return input;
                });
        hiddenData = new double[]{0, 0};
        customData = new double[]{25};
        special = true;
    }

    /** Chance is defined as one divided by the defined warpChance. */
    public WorldWarping setWarpChance(short warpChance) {
        customData[0] = warpChance;
        return this;
    }
}
