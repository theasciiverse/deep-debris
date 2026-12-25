package debris.cube.ability;

import debris.cube.LocalEvent;

public class Hypocrisy extends Ability {
    public Hypocrisy() {
        super("hypocrisy", LocalEvent.BeforeThisChangesHealthOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(input > 0) { //If healing.
                        eventCube.damage(-ability.customData[0], caster, false); //Deal damage.
                    } else if(input < 0) { //If damaging.
                        double targetCurrent = eventCube.getHealth();
                        double targetMaxDivided = eventCube.getMaxHealth()*0.75;
                        double heal = targetCurrent+ability.customData[0] > targetMaxDivided ? targetMaxDivided-targetCurrent : ability.customData[0];
                        eventCube.heal(heal, caster, false); //Heal.
                    }

                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Hypocrisy setStack(double stack) {
        customData[0] = stack;
        return this;
    }
}
