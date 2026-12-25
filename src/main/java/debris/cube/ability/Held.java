package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Held extends Ability {
    public Held() {
        super("held", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(ability.customData[1] == -1) {
                        ability.customData[1] = caster.opaque ? 1 : 0;
                    }
                    caster.opaque = false;

                    ability.customData[0]--;
                    if(ability.customData[0] <= 0) {
                        caster.opaque = ability.customData[1] == 1;
                        caster.removeAbility(ability, caster, true);
                    }
                    return input;
                });
        customData = new double[]{Game.second*35, -1};
        playerMayRemove = false;
        stacking = true;
    }

    public Held setDuration(short ticks) {
        customData[0] = ticks;
        return this;
    }
}
