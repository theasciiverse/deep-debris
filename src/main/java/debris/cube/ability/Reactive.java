package debris.cube.ability;

import debris.cube.LocalEvent;

public class Reactive extends Ability {
    public Reactive() {
        super("reactive", LocalEvent.AfterThisEntersCube,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        eventCube.addAbility(new Poison().setPoison(ability.customData[0]), caster, false);
                        caster.addAbility(new Poison().setPoison(ability.customData[1]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{2, 1};
    }

    public Reactive setToxins(double toxins) {
        customData[0] = toxins;
        return this;
    }

    public Reactive setSelfToxins(double toxins) {
        customData[1] = toxins;
        return this;
    }
}
