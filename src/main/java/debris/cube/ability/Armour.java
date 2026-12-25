package debris.cube.ability;

import debris.cube.LocalEvent;

public class Armour extends Ability {
    public Armour() {
        super("armour", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> input-ability.customData[0]);
        customData = new double[]{1};
        stacking = true;
        common = true;
    }

    public Armour setArmour(double armour) {
        customData[0] = armour;
        return this;
    }
}
