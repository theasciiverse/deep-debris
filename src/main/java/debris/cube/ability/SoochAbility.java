package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.CubeRegistry;
import debris.cube.LocalEvent;
import debris.world.CreationType;

public class SoochAbility extends Ability {
    public SoochAbility() {
        super("sooch", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);
                    Cube[] applicable =
                            CubeRegistry.getRegistry().getRegistryItems().stream().filter(
                                    c -> (c.category == CubeCategory.FEATURE || c.category == CubeCategory.VOLATILE)
                                            && c.baseWeight > caster.getHealth()).toArray(Cube[]::new);

                    world.createCube(applicable[world.rand.nextInt(applicable.length)], worldPos, false, caster,
                            CreationType.CUBE);
                    return input;
                });
    }
}
