package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.lang.reflect.InvocationTargetException;

public class Rebirth extends Ability {
    public Rebirth() {
        super("rebirth", LocalEvent.AfterThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            if(ability.customData[0] > 0) {
                try {
                    ability.customData[0]--;
                    Cube newCube = caster.getClass().getDeclaredConstructor().newInstance();
                    newCube.removePreInitAbility("rebirth"); //Remove any base rebirth if it has any, to avoid conflicts.

                    newCube.getOriginalAbilities().add(ability);
                    world.createCube(newCube, world.getCubePos(caster), false, caster, CreationType.CUBE, false);

                    //Remove this ability if stacks are now 0.
                    if(ability.customData[0] <= 0) {
                        newCube.removeAbility(ability, caster, false);
                    }
                } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                        NoSuchMethodException e) {
                    throw new RuntimeException(e);
                }
            } else {
                caster.removeAbility(ability, caster, false);
            }
            return input;
        });
        customData = new double[]{1};
        stacking = true;
    }

    public Rebirth setLives(short lives) {
        customData[0] = lives;
        return this;
    }
}
