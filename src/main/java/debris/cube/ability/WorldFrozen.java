package debris.cube.ability;

import debris.world.event.WorldEvent;

public class WorldFrozen extends Ability {
    public WorldFrozen() {
        super("world_frozen", WorldEvent.CubeCreates, (caster, culprit, eventCube, world, ability, input) -> {
            if(AbilityMethods.isAbilityContainedInCube("liquid",eventCube)) {
                eventCube.addAbility(new Freezing().setDelay((short)ability.customData[0]), caster, false);
            }
            return input;
        });
        customData = new double[]{new Freezing().customData[1]}; //Use default.
        special = true;
    }
}
