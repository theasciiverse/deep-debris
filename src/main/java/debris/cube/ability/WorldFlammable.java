package debris.cube.ability;

import debris.world.event.WorldEvent;

public class WorldFlammable extends Ability {
    public WorldFlammable() {
        super("world_flammable", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.getOriginalFactions().contains(16)) {
                        eventCube.addAbility(new Strength(), caster, false);
                    }
                    return input;
                });
        this.special = true;
    }
}
