package debris.cube.ability;

import debris.cube.LocalEvent;
import debris.cube.content.Maggot;
import debris.world.CreationType;

public class Writhing extends Ability {
    public Writhing() {
        super("writhing", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);

                    culprit.damage(ability.customData[0], caster, true);

                    world.createCube(new Maggot(), worldPos, false, caster, CreationType.CUBE);
                    if(world.rand.nextInt(100) < ability.customData[1]) {
                        world.createCube(new Maggot(), worldPos, false, caster, CreationType.CUBE);
                    }

                    return input;
                });
        customData = new double[]{2, 75};
    }
}
