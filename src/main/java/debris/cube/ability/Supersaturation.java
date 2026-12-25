package debris.cube.ability;

import debris.cube.LocalEvent;

public class Supersaturation extends Ability {
    public Supersaturation() {
        super("supersaturation", LocalEvent.BeforeThisDamages, (caster, culprit, eventCube, world, ability, input) -> {
            String charge = "Charge";
            double formerCharge = caster.customData.getDouble(charge);
            if(formerCharge >= ability.customData[1]) {
                caster.customData.put(charge, formerCharge-ability.customData[1]);
                ability.makeAbilitySoundRequest(world);
                return input-ability.customData[0];
            }
            return input;
        });
        customData = new double[]{4, 3, 14}; //Armour, Charge loss on hit, and *displayed* Charge capacity, respectively.
        addComplement(new Wirable().setCapacity(customData[2]));
    }

    public Supersaturation setArmour(double armour) {
        customData[0] = armour;
        return this;
    }

    public Supersaturation setChargeLoss(short chargeLoss) {
        customData[1] = chargeLoss;
        return this;
    }

    public Supersaturation setCapacity(short capacity) {
        customData[2] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
