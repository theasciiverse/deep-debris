package debris.cube.ability;

import debris.cube.LocalEvent;

public class WorldSpontaneousCombustion extends Ability {
    public WorldSpontaneousCombustion() {
        super("world_spontaneous_combustion", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            if(!world.addToVolatileWeights("wildfire", -16, false)) {
                int currentWeight = world.getVolatileWeight("wildfire");
                world.addToVolatileWeights("wildfire", Math.max(currentWeight/2, currentWeight*2), true);
            }
            return input;
        });
        this.special = true;
    }
}
