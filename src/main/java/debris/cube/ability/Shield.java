package debris.cube.ability;

import debris.Game;
import debris.cube.LocalEvent;

public class Shield extends Ability {
    public Shield() {
        super("shield", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    double adjustedDamage = Math.max(0, input-ability.customData[2]);
                    ability.customData[2] = Math.max(0, ability.customData[2]-input);

                    return adjustedDamage;
                });
        customData = new double[]{0, Game.second, 0, 2};
        addComplement(new ShieldRegenerationComplement());
    }

    public Shield setTimer(short timer) {
        customData[1] = timer;
        return this;
    }

    public Shield setCap(double cap) {
        customData[3] = cap;
        return this;
    }
}
