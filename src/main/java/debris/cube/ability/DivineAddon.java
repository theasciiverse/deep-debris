package debris.cube.ability;

import debris.world.event.WorldEvent;

import java.util.List;

public class DivineAddon extends Ability {
    public DivineAddon() {
        super("divine_addon", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube != caster && (input == 1 || input == 3)) {
                        List<Ability> casterAbilities = caster.getAbilities();
                        for(Ability newAbility : casterAbilities) {
                            if((!newAbility.special || !eventCube.getAbilities().contains(newAbility)) && newAbility != ability) {
                                eventCube.addAbility(newAbility.copy(eventCube), caster, false);
                            }
                        }
                        world.killCube(caster, caster, true);
                    }
                    return input;
                });
        special = true;
        common = true;
    }
}
