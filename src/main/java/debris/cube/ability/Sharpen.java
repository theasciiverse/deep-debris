package debris.cube.ability;

import debris.Game;
import debris.cube.LocalEvent;

public class Sharpen extends Ability {
    public Sharpen() {
        super("sharpen", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    String charge = "Charge";
                    double formerCharge = caster.customData.getDouble(charge);
                    if(formerCharge >= ability.customData[0]) {
                        caster.customData.put(charge, formerCharge-ability.customData[0]);
                        ability.makeAbilitySoundRequest(world);
                        eventCube.addAbility(new Sharp().setDuration(ability.customData[2]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{10, 30, Game.second*60};
        addComplement(new Wirable().setCapacity(customData[1]));
    }

    public Sharpen setChargeLoss(short chargeLoss) {
        customData[0] = chargeLoss;
        return this;
    }

    public Sharpen setCapacity(short capacity) {
        customData[1] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }

    public Sharpen setEffectDuration(double duration) {
        customData[2] = duration;
        return this;
    }
}
