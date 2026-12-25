package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Facilitate extends Ability {
    public Facilitate() {
        super("facilitate", WorldEvent.CubeCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    for(Ability targetAb : eventCube.getAbilities()) {
                        if(targetAb.worldTrigger == WorldEvent.EveryTick) {
                            for(int i = 0; i < ability.customData[0] && eventCube.living; i++) {
                                targetAb.action.onTrigger(eventCube, caster, eventCube, world, targetAb, world.getTicksElapsed());
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{Game.second};
    }

    public Facilitate setAdvanceTicks(double ticks) {
        customData[0] = ticks;
        return this;
    }
}
