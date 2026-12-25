package debris.cube.ability;

import debris.render.screen.WorldScreen;
import debris.world.event.WorldEvent;

public class PlayerAnimation extends Ability {
    public PlayerAnimation() {
        super("transmission-animation_(player)", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability,
                                                                        input) -> {
            if(caster.living) {
                if(WorldScreen.atkHeld) {
                    caster.tile = "Թ";
                } else {
                    caster.tile = "@";
                }
            } else {
                caster.tile = "ζ";
            }
            return input;
        });
        addComplement(new PlayerDamageAlert());
        this.special = true;
        this.playerMayRemove = false;
    }
}
