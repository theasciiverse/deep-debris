package debris.cube.ability;

import debris.world.event.WorldEvent;

public class WorldVitrines extends Ability {
    public WorldVitrines() {
        super("world_vitrines", WorldEvent.CubeCreates, (caster, culprit, eventCube, world, ability, input) -> {
            eventCube.addAbility(new Vitrine().setStacks(ability.customData[0]), caster, false);
            return input;
        });
        customData = new double[]{1};
        special = true;
    }

    public WorldVitrines setPotency(double potency) {
        customData[0] = potency;
        return this;
    }
}
