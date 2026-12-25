package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class Reinforced extends Ability {
    public Reinforced() {
        super("reinforced", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    double reinforce = 0;
                    for(List<Cube> cubes : AbilityMethods.getAllAdjacentCubes(world.getCubePos(caster), world)) {
                        if(cubes != null && !cubes.isEmpty()) {reinforce += ability.customData[0];}
                    }
                    eventCube.changeMaxHealth(reinforce, caster, false);
                    eventCube.heal(reinforce, caster, false);
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Reinforced setReinforce(double reinforceHp) {
        customData[0] = reinforceHp;
        return this;
    }
}
