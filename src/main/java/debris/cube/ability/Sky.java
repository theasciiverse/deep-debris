package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

public class Sky extends Ability {
    public Sky() {
        super("sky", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] < ability.customData[2]) {
                        return input;
                    }

                    ability.customData[1] = 0;

                    //Get heights.
                    IntList heights = new IntArrayList();
                    int zBelowCaster = caster.z-1;
                    for(int x = 0; x < world.size; x++) {
                        for(int y = 0; y < world.size; y++) {
                            heights.add(world.findHighestZOfXYWithStartZ((short)x, (short)y, zBelowCaster, true));
                        }
                    }

                    //Get goal.
                    //Should be average of height list+extra float or default to extra float if empty.
                    int heightGoal = (int)(heights.intStream().sum()/(double)world.area+ability.customData[0]);

                    //If height goal is met, do nothing.
                    if(caster.z == heightGoal) {return input;}

                    //Attempt to move.
                    int worldPos = world.toMap(caster.x, caster.y, caster.z);
                    int newPos = worldPos +
                            (int)(Math.signum(heightGoal-caster.z))*world.area; //-1 or 1.
                    if(world.canMoveInto(newPos)) {
                        world.setCubePosition(caster, newPos, false, caster);
                    }

                    return input;
                });
        customData = new double[]{10, 0, Game.second*5};
    }

    public Sky setExtraFloat(short aboveAveragefloating) {
        customData[0] = aboveAveragefloating;
        return this;
    }

    public Sky setFloatRate(int ticksToApproach) {
        customData[2] = ticksToApproach;
        return this;
    }
}
