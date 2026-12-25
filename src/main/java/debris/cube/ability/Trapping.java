package debris.cube.ability;

import debris.cube.LocalEvent;

public class Trapping extends Ability {
    public Trapping() {
        super("trapping", LocalEvent.BeforeCubeLeavesThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube) && world.rand.nextInt(0, 100) < ability.customData[0]) {
                        return world.getCubePos(caster);
                    }
                    return input;
                });
        customData = new double[]{50};
    }

    public Trapping setStrength(int strength) {
        customData[0] = strength;
        return this;
    }
}
