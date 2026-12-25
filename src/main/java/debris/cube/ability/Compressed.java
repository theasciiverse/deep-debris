package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.lang.reflect.InvocationTargetException;

public class Compressed extends Ability {
    public Compressed() {
        super("compressed", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);

                    try {
                        for(int i = 0; i < ability.customData[0]; i++) {
                            Cube newCube = caster.getClass().getDeclaredConstructor().newInstance();
                            newCube.fragments[0] = (int)Math.max(0, newCube.fragments[0]/(ability.customData[0]+1));
                            newCube.removePreInitAbility("compressed");
                            world.createCube(newCube, worldPos, false, caster, CreationType.CUBE, false);
                        }
                    } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                            NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }

                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Compressed setPacking(int packing) {
        customData[0] = packing;
        return this;
    }

}
