package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;
import debris.world.CreationType;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class Backup extends Ability {
    public Backup() {
        super("backup", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);
                    List<Cube> posList = world.cubes.get(worldPos);

                    if(posList == null || (posList.size() == 1 && posList.contains(caster))) {
                        try {
                                Cube newCube = caster.getClass().getDeclaredConstructor().newInstance();
                                newCube.setFragments(new int[6]);
                                world.createCube(newCube, worldPos, false, caster, CreationType.CUBE, false);
                        } catch(InstantiationException|IllegalAccessException|InvocationTargetException|
                                NoSuchMethodException e) {
                            throw new RuntimeException(e);
                        }
                    }



                    return input;
                });
        special = true;
    }

}
