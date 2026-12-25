package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Touch extends Ability {
    public Touch() {
        super("touch", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(below != null && !below.isEmpty()) {below.get(below.size()-1).damage(ability.customData[0], caster, false);}
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Touch setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
