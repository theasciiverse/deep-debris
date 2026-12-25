package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Sharp extends Ability {
    public Sharp() {
        super("sharp", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]--; //Decrement timer stack.
            if(ability.customData[0] <= 0) {
                caster.removeAbility(ability, caster, false);
            }
            return input;
        });
        customData = new double[]{Game.second*60};
        addComplement(new Pierce());
        stacking = true;
    }

    public Sharp setDuration(double duration) {
        customData[0] = duration;
        return this;
    }
}
