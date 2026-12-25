package debris.cube.ability;

import debris.cube.CubeRegistry;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.util.Objects;

public class SolidWater extends Ability {
    public SolidWater() {
        super("solid_state_(water)", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    world.createCube(Objects.requireNonNull(CubeRegistry.getRegistry().fromId("water")), caster.x,
                            caster.y, caster.z, false, caster, CreationType.CUBE);
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }
}
