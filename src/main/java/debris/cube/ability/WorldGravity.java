package debris.cube.ability;

import debris.world.event.WorldEvent;

public class WorldGravity extends Ability {
    public WorldGravity() {
        super("world_gravity", WorldEvent.CubeCreates, (caster, culprit, eventCube, world, ability, input) -> {
            if(!AbilityMethods.isAbilityContainedInCube("hover_gravity",eventCube)) {
                eventCube.addAbility(new Weight().setHover((short)5), caster, false);
            }
            return input;
        });
        special = true;
    }
}
