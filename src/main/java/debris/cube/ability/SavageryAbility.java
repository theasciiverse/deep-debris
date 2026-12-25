package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class SavageryAbility extends Ability {
    public SavageryAbility() {
        super("savagery", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                target.addAbility(new Brutality().setStacks(ability.customData[0]).setDuration(ability.customData[1]), caster, false);
            }
            return input;
        });
        customData = new double[]{2, Game.second*20};
    }

    public SavageryAbility setStrength(double strength) {
        customData[0] = strength;
        return this;
    }

    public SavageryAbility setDuration(double duration) {
        customData[1] = duration;
        return this;
    }

}
