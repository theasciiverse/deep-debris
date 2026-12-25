package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Fetter extends Ability {
    public Fetter() {
        super("fetter", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                target.addAbility(new Fettered().setChance(ability.customData[0]), caster, false);
            }
            return input;
        });
        customData = new double[]{40};
    }

    public Fetter setChance(double chance) {
        customData[0] = chance;
        return this;
    }
}
