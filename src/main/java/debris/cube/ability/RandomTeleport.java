package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class RandomTeleport extends Ability {
    public RandomTeleport() {
        super("random_teleport", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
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
                        while(invalid && att < 200) {
                            tpZ = (short)world.rand.nextInt(world.lowestLayer+1, highest+2);
                            tpPos = world.toMap(tpX, tpY, tpZ);
                            tpBelow = world.cubes.get(tpPos-(world.area));

                            if(world.isPositionEmpty(tpPos) && tpBelow != null && !tpBelow.isEmpty()) {
                                invalid = false;
                            } else {
                                att++;
                            }
                        }
                        if(invalid) {tpPos = world.getCubePos(caster);}
                        world.setCubePosition(eventCube, tpPos, false, caster);
                    }
                    return input;
                });
        hiddenData = new double[]{0, 0};
    }
}
