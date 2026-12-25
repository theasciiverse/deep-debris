package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Nanobots extends Ability {
    public Nanobots() {
        super("nanobots", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                String charge = "Charge";
                double formerCharge = caster.customData.getDouble(charge);

                if(formerCharge >= ability.customData[2] && caster.getHealth() < caster.getMaxHealth()) {
                    caster.customData.put(charge, formerCharge-ability.customData[2]);
                    caster.heal(caster.getMaxHealth()-caster.getHealth(), caster, false);
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second*4, 3};
        addComplement(new Wirable().setCapacity(customData[2]));
    }

    public Nanobots setChargeCost(short chargeCost) {
        customData[2] = chargeCost;
        return this;
    }

    public Nanobots setTicksUntilRecovery(short ticksUntilRecovery) {
        customData[1] = ticksUntilRecovery;
        return this;
    }
}
