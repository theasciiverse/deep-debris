package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.lang.reflect.InvocationTargetException;

public class Growing extends Ability {
    public Growing() {
        super("growing", LocalEvent.AfterThisChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);
                    final int worldPosAbove = worldPos+world.area;
                    if(caster.getHealth() >= ability.customData[0] && world.canMoveInto(worldPosAbove)) {
                        try {
                            Cube newCube = caster.getClass().getDeclaredConstructor().newInstance();
                            for(int i = 0; i < newCube.fragments.length; i++) {
                                newCube.fragments[i] = newCube.fragments[i]/2;
                            }
                            world.createCube(newCube, worldPosAbove, false, caster, CreationType.CUBE);
                            caster.damage(ability.customData[1], caster, false);
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                    }



                    return input;
                });
        customData = new double[]{10, 5};
        special = true;
    }

    public Growing setHealthThreshold(int threshold) {
        customData[0] = threshold;
        return this;
    }

    public Growing setGrowDamage(int damage) {
        customData[1] = damage;
        return this;
    }

}
