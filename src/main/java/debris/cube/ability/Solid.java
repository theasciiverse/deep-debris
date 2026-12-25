package debris.cube.ability;

import debris.cube.LocalEvent;

public class Solid extends Ability {
    public Solid() {
        super("solid", LocalEvent.BeforeThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            caster.addAbility(new Liquid(), caster, false); //Add Liquid.
            caster.opaque = false;
            caster.removeAbility(ability, caster, true); //Remove this ability.
            caster.heal(Math.abs(caster.getHealth())+caster.getMaxHealth(), caster, false); //Full heal.
            return 0; //Don't die.
        });
        common = true; //Caused by Ordeal so it'd be everywhere.
    }
}
