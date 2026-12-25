package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Displace extends Ability {
    public Displace() {
        super("displace", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                target.addAbility(new Held().setDuration((short)ability.customData[0]), caster, false);
            }
            return input;
        });
        customData = new double[]{64*Game.second};
    }

    public Displace setTicks(double duration) {
        customData[0] = duration;
        return this;
    }
}
