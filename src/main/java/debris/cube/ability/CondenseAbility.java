package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class CondenseAbility extends Ability {
    public CondenseAbility() {
        super("condense", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                Ability preexistingDense = AbilityMethods.findAbilityInCube("dense", target);
                if(preexistingDense == null) {
                    target.addAbility(new Dense().setStacks(ability.customData[0]).setDuration(ability.customData[1]), caster, false);
                } else {
                    ((Dense)preexistingDense).addStacks(ability.customData[0]);
                }
            }
            return input;
        });
        customData = new double[]{1, Game.second*30};
    }

    public CondenseAbility setStacks(double stacks) {
        customData[0] = stacks;
        return this;
    }

    public CondenseAbility setDuration(double duration) {
        customData[1] = duration;
        return this;
    }

}
