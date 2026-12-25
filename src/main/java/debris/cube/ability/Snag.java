package debris.cube.ability;

import debris.cube.LocalEvent;

public class Snag extends Ability {
    public Snag() {
        super("snag", LocalEvent.BeforeCubeLeavesThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(!AbilityMethods.isAlly(caster, eventCube)) {
                        caster.damage(ability.customData[0], eventCube, false);
                        return world.getCubePos(caster);
                    }
                    return input;
                });
        customData = new double[]{1};
        stacking = true;
    }

    public Snag setDamage(double damage) {
        customData[0] = damage;
        return this;
    }
}
