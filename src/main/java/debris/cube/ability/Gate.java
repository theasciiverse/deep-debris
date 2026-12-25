package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Gate extends Ability {
    public Gate() {
        super("gate", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            String charge = "Charge";
            double formerCharge = caster.customData.getDouble(charge);
            if(formerCharge>0) {
                if(ability.customData[0] >= ability.customData[1]) { //Every second, by default
                    caster.customData.put(charge, formerCharge-1);
                    ability.customData[0] = 0;
                }
                ability.customData[0]++;
                if(caster.opaque) {
                    caster.opaque = false;
                    ability.makeAbilitySoundRequest(world);
                }
            } else {
                ability.customData[0] = 0;
                caster.opaque = true;
            }
            return input;
        });
        customData = new double[]{0, Game.second};
    }

    public Gate setPowerLossTicks(short powerLossTicks) {
        customData[1] = powerLossTicks;
        return this;
    }
}
