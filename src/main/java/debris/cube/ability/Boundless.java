package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;

/**
 * Boundless creatures forcibly attempt to move in any 26 directions every assigned amount of ticks. As such, pairing with
 * HoverGravity may be recommended.
 */
public class Boundless extends Ability {
    public Boundless() {
        super("boundless", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) { //Every second
                RestorableUniformRandomProvider rand = world.rand;
                int[] incs = new int[3];
                int newX;
                int newY;
                int newZ;
                for(int att = 0; att < 2; att++) {
                    //Get increments.
                    for(int i = 0; i < incs.length; i++) {
                        incs[i] = rand.nextInt(-1, 2);
                    }

                    //Set new attempted positions.
                    newX = caster.x+incs[0];
                    newY = caster.y+incs[1];
                    newZ = caster.z+incs[2];

                    int newPos = world.toMap((short)(newX), (short)(newY), (short)(newZ));
                    List<Cube> destinationCubes = world.cubes.get(newPos);
                    //Try to move.
                    if(world.isXYZValid((short)newX, (short)newY, newZ) && (destinationCubes == null || destinationCubes.size() < world.MAXIMUM_4D)) {
                        //If space it attempts to move is non-opaque.
                        world.setCubePosition(caster, newPos, false, caster);
                        break;
                    }
                }
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second};
    }

    public Boundless setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }
}
