package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

/**
 * Lurking creatures attempt to move in any 8 directions every assigned amount of ticks.
 * Lurkers are half as likely to remain stationary on an axis as they are to be translated.
 */
public class Lurking extends Ability {
    public Lurking() {
        super("lurking", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second
                        RestorableUniformRandomProvider rand = world.rand;
                        for(int att = 0; att < 12; att++) {
                            int xInc = rand.nextInt(-1, 3);
                            if(xInc == 2) {xInc = 0;}
                            int yInc = rand.nextInt(-1, 3);
                            if(yInc == 2) {yInc = 0;}
                            if(world.canMoveInto((short)(caster.x+xInc), (short)(caster.y+yInc), caster.z)) { //If space
                                // it attempts to move is non-opaque.
                                world.setCubePosition(caster, (short)(caster.x+xInc), (short)(caster.y+yInc), caster.z,
                                        false, caster);
                                break;
                            }
                        }
                        ability.customData[0] = 0;
                    }

                    return input;
                });
        customData = new double[]{0, Game.second};
    }

    public Lurking setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }
}
