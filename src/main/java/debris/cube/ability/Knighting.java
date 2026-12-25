package debris.cube.ability;

import debris.Game;
import debris.cube.content.Knight;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class Knighting extends Ability {
    public Knighting() {
        super("knighting", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            String charge = "Charge";
            double formerCharge = caster.customData.getDouble(charge);

            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                int posAbove = world.getCubePos(caster)+world.area;
                if(world.canMoveInto(posAbove)) {
                    world.createCube(new Knight(), posAbove, false, caster, CreationType.CUBE);
                    if(formerCharge >= 1) {
                        caster.customData.put(charge, formerCharge-1);
                        ability.customData[0]+=Game.second*10;
                    }
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second*30};
    }

    public Knighting setTicksUntilCreation(short ticksUntilCreation) {
        customData[1] = ticksUntilCreation;
        return this;
    }
}
