package debris.cube.ability;

import debris.world.event.WorldEvent;

public class WorldViolence extends Ability {
    public WorldViolence() {
        super("world_violence", WorldEvent.CubeDamaging,
                (caster, culprit, eventCube, world, ability, input) -> input+1);
        this.special = true;
    }
}
