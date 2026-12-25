package debris.cube.ability;

import debris.Game;
import debris.cube.content.Wraith;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

public class DeepShade extends Ability {
    public DeepShade() {
        super("deep_shade", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++;
            if(ability.customData[1] >= ability.customData[2]) {
                ability.customData[1] = 0;

                String charge = "Charge";
                double formerCharge = caster.customData.getDouble(charge);
                if(formerCharge >= ability.customData[0]) {
                    world.createCube(new Wraith(), world.toMap(caster.x, caster.y, caster.z), false, caster, CreationType.CUBE);
                    world.killCube(caster, caster, true);
                    ability.makeAbilitySoundRequest(world);
                }
            }
            return input;
        });
        customData = new double[]{5, 0, Game.second, 5}; //Charge requirement, ticker, time threshold, and capacity.
        addComplement(new Wirable().setCapacity(customData[3]));
    }

    public DeepShade setChargeReq(short chargeReq) {
        customData[0] = chargeReq;
        return this;
    }

    public DeepShade setTimer(double timer) {
        customData[2] = timer;
        return this;
    }

    public DeepShade setCapacity(short capacity) {
        customData[3] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
