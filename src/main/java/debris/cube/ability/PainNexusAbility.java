package debris.cube.ability;

import debris.world.event.WorldEvent;

public class PainNexusAbility extends Ability {
    public PainNexusAbility() {
        super("pain_nexus", WorldEvent.CubeDamaging,
                (caster, culprit, eventCube, world, ability, input) -> {
                    String charge = "Charge";
                    double formerCharge = caster.customData.getDouble(charge);
                    if(formerCharge >= ability.customData[0]) {
                        caster.customData.put(charge, formerCharge-1);
                        input--;
                    }
                    caster.damage(input, caster, true);
                    return 0;
                });
        customData = new double[]{1, 5};
        addComplement(new Wirable().setCapacity(customData[1]));
    }

    public PainNexusAbility setChargeLoss(short chargeLoss) {
        customData[0] = chargeLoss;
        return this;
    }

    public PainNexusAbility setCapacity(short capacity) {
        customData[1] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
