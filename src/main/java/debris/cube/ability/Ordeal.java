package debris.cube.ability;

import debris.cube.LocalEvent;

public class Ordeal extends Ability {
    public Ordeal() {
        super("ordeal", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            for(Ability newAbility : caster.getAbilities()) {
                if(newAbility != ability) { //Should not copy itself.
                    world.worldCube.addAbility(newAbility.copy(eventCube), caster, false);
                }
            }
            world.killCube(caster, caster, true);
            return input;
        });
        common = true;
        special = true;
    }
}
