package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.World;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

/**
 * Mobile creatures attempt to move in any 26 directions every assigned amount of ticks. As such, pairing with
 * HoverGravity may be recommended.
 * Mobiles are half as likely to remain stationary on an axis as they are to be translated.
 */
public class Mobile extends Ability {
    public Mobile() {
        super("mobile", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) { //Every second
                doMobileMovement(world, caster);
                ability.customData[0] = 0;
            }
            return input;
        });
        customData = new double[]{0, Game.second};
        common = true;
    }

    public Mobile setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }

    public static void doMobileMovement(World world, Cube caster) {
        RestorableUniformRandomProvider rand = world.rand;
        int[] incs = new int[3];
        int newX;
        int newY;
        int newZ;
        for(int att = 0; att < 30; att++) {
            //Get increments.
            for(int i = 0; i < incs.length; i++) {
                incs[i] = rand.nextInt(-1, 3);
            }

            //Set new attempted positions.
            if(incs[0] == 2) {
                newX = caster.x;
            } else {newX = caster.x + incs[0];}
            if(incs[1] == 2) {
                newY = caster.y;
            } else {newY = caster.y + incs[1];}
            if(incs[2] == 2) {
                newZ = caster.z;
            } else {newZ = caster.z + incs[2];}

            //Try to move.
            if(world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) {
                //If space it attempts to move is non-opaque.
                world.setCubePosition(caster, (short)(newX), (short)(newY), (short)(newZ), false, caster);
                break;
            }
        }
    }

    public static int[] calculateMobileMovement(World world, Cube caster) {
        RestorableUniformRandomProvider rand = world.rand;
        int[] incs = new int[3];
        int newX;
        int newY;
        int newZ;
        for(int att = 0; att < 30; att++) {
            //Get increments.
            for(int i = 0; i < incs.length; i++) {
                incs[i] = rand.nextInt(-1, 3);
            }

            //Set new attempted positions.
            if(incs[0] == 2) {
                newX = caster.x;
            } else {newX = caster.x + incs[0];}
            if(incs[1] == 2) {
                newY = caster.y;
            } else {newY = caster.y + incs[1];}
            if(incs[2] == 2) {
                newZ = caster.z;
            } else {newZ = caster.z + incs[2];}

            //Try to move.
            if(world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) {
                //If space it attempts to move is non-opaque.
                return new int[]{(short)(newX), (short)(newY), (short)(newZ)};
            }
        }
        return new int[]{caster.x, caster.y, caster.z};
    }
}
