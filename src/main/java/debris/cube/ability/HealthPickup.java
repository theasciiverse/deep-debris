package debris.cube.ability;

import debris.cube.LocalEvent;

public class HealthPickup extends Ability {
    public HealthPickup() {
        super("health_pickup", LocalEvent.AfterCubeEntersThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(eventCube.getHealth() < eventCube.getMaxHealth()) {
                        world.killCube(caster, eventCube, true);
                        eventCube.heal(ability.customData[0], caster, false);
                    }
                    return input;
                });
        customData = new double[]{3};
    }

    public HealthPickup setHeal(int heal) {
        customData[0] = heal;
        return this;
    }
}
