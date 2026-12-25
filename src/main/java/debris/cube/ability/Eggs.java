package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.lang.reflect.InvocationTargetException;

public class Eggs extends Ability {
    public Eggs() {
        super("eggs", LocalEvent.AfterThisDamagesOther,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster != eventCube && input > 0 && eventCube.getHealth()+input > 0 && ability.hiddenData[0] == 0) {
                        ability.customData[0]++;
                        if(ability.customData[0] >= ability.customData[1]) {
                            try {
                                Cube newCube;
                                for(int i = 0; i < ability.customData[2]; i++) {
                                    newCube = caster.getClass().getDeclaredConstructor().newInstance();
                                    world.createCube(newCube, world.getCubePos(caster), false, caster, CreationType.CUBE);
                                }
                                ability.hiddenData[0] = 1;
                                world.killCube(caster, caster, false);
                            } catch(InstantiationException|IllegalAccessException|InvocationTargetException|NoSuchMethodException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{0, 4, 5}; //Ticker, threshold, and how many spawns upon meeting threshold, respectively.
        hiddenData = new double[]{0};
    }

    public Eggs setThreshold(double threshold) {
        customData[1] = threshold;
        return this;
    }

    public Eggs setSpawns(byte spawns) {
        customData[2] = spawns;
        return this;
    }
}
