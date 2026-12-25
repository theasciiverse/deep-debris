package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

import java.util.List;

public class Liquid extends Ability {
    public Liquid() {
        super("liquid", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    List<Cube> minglers = world.cubes.get(worldPos);
                    if(minglers==null) {return input;} /*If this was called by a cube that's dead, it's not in the world anymore so there's no use
                    moving it.*/

                    if(ability.customData[0]%3 == 1) { //Every three ticks
                        if(world.isPositionEmpty(worldPos-world.area)) { //If space below is empty.
                            world.setCubePosition(caster, worldPos-world.area, false, caster);
                        } else if(minglers.size() > 1 && world.canMoveInto(worldPos+world.area) && (!world.canMoveInto(worldPos)
                                || AbilityMethods.isAbilityContainedInAllCubes("liquid",
                                minglers))) { //Moving upwards if inside another liquid (regardless of opacity) or opaque cube.
                            world.setCubePosition(caster, worldPos+world.area, false, caster);
                        }
                    }
                    if(ability.customData[0] >= ability.customData[1] || minglers.size() > world.MAXIMUM_4D) { //Every second
                        // (default)
                        RestorableUniformRandomProvider rand = world.rand;
                        int xInc = rand.nextInt(-1, 2);
                        int yInc = (byte)rand.nextInt(-1, 2);
                        if(world.canMoveInto((short)(caster.x+xInc), (short)(caster.y+yInc), caster.z)) { //If space
                            // it attempts to move is non-opaque.
                            world.setCubePosition(caster, (short)(caster.x+xInc), (short)(caster.y+yInc), caster.z,
                                    false, caster);
                        }
                        ability.customData[0] = 0;
                    }
                    ability.customData[0]++;
                    return input;
                });
        customData = new double[]{0, Game.second};
        common = true;
    }

    public Liquid setTicksUntilMove(short ticksUntilMove) {
        customData[1] = ticksUntilMove;
        return this;
    }
}
