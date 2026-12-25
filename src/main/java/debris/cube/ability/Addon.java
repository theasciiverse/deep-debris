package debris.cube.ability;

import debris.world.event.WorldEvent;

public class Addon extends Ability {
    public Addon() {
        super("addon", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && (input == 1 || input == 3)) {
                        for(Ability newAbility : caster.getAbilities()) {
                            if(!newAbility.special && newAbility != ability && !newAbility.id.equals(ability.id)) {
                                eventCube.addAbility(newAbility.copy(eventCube), caster, false);
                            }
                        }
                        world.killCube(caster, caster, true);
                    }
                    return input;
                });
        common = true;
    }
}
