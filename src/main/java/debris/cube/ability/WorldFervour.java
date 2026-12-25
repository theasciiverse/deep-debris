package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class WorldFervour extends Ability {
    public WorldFervour() {
        super("world_fervour", WorldEvent.CubeDamaging,
                (caster, culprit, eventCube, world, ability, input) -> {
                    for(Ability targetAb : eventCube.getAbilities()) {
                        if(targetAb.worldTrigger == WorldEvent.EveryTick) {
                            for(int i = 0; i < ability.customData[0]; i++) {
                                targetAb.action.onTrigger(targetAb.cubeCaster, caster, targetAb.cubeCaster, world, targetAb, world.getTicksElapsed());
                            }
                        }
                    }

                    return input;
                });
        customData = new double[]{(int)(Game.second/1.5)};
        this.special = true;
    }

    public WorldFervour setAdvanceTicks(int ticks) {
        customData[0] = ticks;
        return this;
    }
}
