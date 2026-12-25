package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Wire extends Ability {
    public Wire() {
        super("wire", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++; //Increment timer.
            if(ability.customData[1] == ability.customData[2]) {
                AbilityMethods.genericTransferCharge(world, caster, ability, 1, false);
                ability.customData[1] = 0;
            }
            return input;
        });
        customData = new double[]{1, 0, (double)(Game.second/2)}; //Capacity (displayed, should be acquired from Wirable).
        addComplement(new Wirable().setCapacity(customData[0]));
        common = true;
    }

    public Wire setTransferRate(short transferRate) {
        customData[2] = transferRate;
        return this;
    }

    public Wire setCapacityBeforeTransfer(double capacityBeforeTransfer) {
        customData[0] = capacityBeforeTransfer;
        complements.get(0).customData[0] = capacityBeforeTransfer;
        return this;
    }
}
