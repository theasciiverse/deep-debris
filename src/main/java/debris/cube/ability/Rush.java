package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Rush extends Ability {
    public Rush() {
        super("rush", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                        ability.customData[0] = 0;

                        //Determine cubes above and cease immediately if there is nothing to do.
                        int abovePos = world.getCubePos(caster)+world.area;
                        if(world.cubes.get(abovePos) == null) {return input;}
                        List<Cube> cubeListAbove = new ArrayList<>(world.cubes.get(abovePos));
                        if(cubeListAbove.isEmpty()) {return input;}

                        //Apply Charge bonuses if relevant.
                        int tickBonus = (int)ability.customData[2];
                        String charge = "Charge";
                        double formerCharge = caster.customData.getDouble(charge);
                        if(formerCharge >= ability.customData[3]) {
                            caster.customData.put(charge, formerCharge-1);
                            tickBonus*=2;
                        }

                        for(Ability targetAb : cubeListAbove.stream().flatMap(c->c.getAbilities().stream()).toList()) {
                            if(targetAb.worldTrigger == WorldEvent.EveryTick) {
                                for(int i = 0; i < tickBonus; i++) {
                                    targetAb.action.onTrigger(targetAb.cubeCaster, caster, targetAb.cubeCaster, world, targetAb, world.getTicksElapsed());
                                }
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, (short)(Game.second/2), 1, 6};
        addComplement(new Wirable().setCapacity(customData[4]));
    }

    public Rush setTickThreshold(double threshold) {
        customData[1] = threshold;
        return this;
    }

    public Rush setAdvanceTicks(double ticks) {
        customData[2] = ticks;
        return this;
    }

    public Rush setChargeThreshold(double threshold) {
        customData[3] = threshold;
        return this;
    }

    public Rush setChargeCapacity(short capacity) {
        customData[4] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
