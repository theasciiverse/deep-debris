package debris.cube.ability;

import debris.Game;
import debris.cube.content.BrokenToy;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class Toymaker extends Ability {
    public Toymaker() {
        super("toymaker", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            String charge = "Charge";
            double formerCharge = caster.customData.getDouble(charge);
            if(formerCharge >= ability.customData[2]) {
                ability.customData[0]++;
                if(ability.customData[0] >= ability.customData[1]) {
                    caster.customData.put(charge, formerCharge-ability.customData[2]);
                    ability.customData[0] = 0;

                    int posAbove = world.getCubePos(caster)+world.area;
                    if(world.canMoveInto(posAbove)) {
                        world.createCube(new BrokenToy(), posAbove, false, caster, CreationType.CUBE);
                    }
                }
            } else {ability.customData[0] = 0;}
            return input;
        });
        customData = new double[]{0, Game.second*10, 3};
    }

    public Toymaker setChargeCost(short chargeCost) {
        customData[2] = chargeCost;
        return this;
    }

    public Toymaker setTicksUntilCreation(short ticksUntilCreation) {
        customData[1] = ticksUntilCreation;
        return this;
    }
}
