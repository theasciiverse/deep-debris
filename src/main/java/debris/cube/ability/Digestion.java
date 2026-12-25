package debris.cube.ability;

import debris.cube.LocalEvent;

public class Digestion extends Ability {
    public Digestion() {
        super("digestion", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster != culprit) {
                        caster.addAbility(new Poison().setPoison(input), caster, true);
                        return 0;
                    }
                    return input;
                });
    }
}
