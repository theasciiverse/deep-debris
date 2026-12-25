package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Fuddle extends Ability {
    public Fuddle() {
        super("fuddle", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                target.addAbility(new Befuddled().setCharges((int)ability.customData[0]), caster, false);
            }
            return input;
        });
        customData = new double[]{33};
    }

    public Fuddle setCharges(double charges) {
        customData[0] = charges;
        return this;
    }
}
