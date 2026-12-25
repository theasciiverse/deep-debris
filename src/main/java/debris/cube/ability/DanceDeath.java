package debris.cube.ability;

import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

public class DanceDeath extends Ability {
    public DanceDeath() {
        super("dance_death", WorldEvent.AfterCubeDies, (caster, culprit, eventCube, world, ability, input) -> {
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
                } else {newX = caster.x+incs[0];}
                if(incs[1] == 2) {
                    newY = caster.y;
                } else {newY = caster.y+incs[1];}
                if(incs[2] == 2) {
                    newZ = caster.z;
                } else {newZ = caster.z+incs[2];}

                //Try to move.
                if(world.canMoveInto((short)(newX), (short)(newY), (short)(newZ))) {
                    //If space it attempts to move is non-opaque.
                    world.setCubePosition(caster, (short)(newX), (short)(newY), (short)(newZ), false, caster);
                    break;
                }
            }
            return input;
        });
    }
}
