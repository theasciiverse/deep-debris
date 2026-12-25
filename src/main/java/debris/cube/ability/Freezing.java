package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Freezing extends Ability {
    public Freezing() {
        super("freezing", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        ability.customData[0] = 0;
                        caster.opaque = true;
                        caster.addAbility(new Solid(), caster, false);
                        caster.removeAllAbility("liquid", caster, false);
                        caster.removeAbility(ability, caster, true);
                    }
                    return input;
                });
        customData = new double[]{0, Game.second*45};
        common = true; //Caused by Ordeal so it'd be everywhere.
    }

    public Freezing setDelay(short ticks) {
        customData[1] = ticks;
        return this;
    }
}
