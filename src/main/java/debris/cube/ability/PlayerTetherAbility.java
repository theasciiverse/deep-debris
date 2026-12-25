package debris.cube.ability;

import debris.world.event.WorldEvent;

public class PlayerTetherAbility extends Ability {
    public PlayerTetherAbility() {
        super("player_tether", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(world.playerTether != null && !world.playerTether.living) {
                        world.killCube(caster, caster, false);
                    }
                    return input;
                });
        common = true;
        special = true;
        playerMayRemove = false;
    }
}
