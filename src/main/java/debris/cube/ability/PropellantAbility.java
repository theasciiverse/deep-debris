package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class PropellantAbility extends Ability {
    public PropellantAbility() {
        super("propellant", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(below != null && !below.isEmpty()) {
                        Cube target = below.get(below.size()-1);
                        target.addAbility(new Propel().setPropel(ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{1};
    }

    public PropellantAbility setPropel(double propel) {
        customData[0] = propel;
        return this;
    }
}
