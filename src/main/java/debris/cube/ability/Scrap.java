package debris.cube.ability;

import debris.cube.LocalEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

public class Scrap extends Ability {
    public Scrap() {
        super("scrap", LocalEvent.BeforeThisDies, (caster, culprit, eventCube, world, ability, input) -> {
            RestorableUniformRandomProvider rand = world.rand;
            for(int i = 0; i < ability.customData[0]; i++) {
                caster.fragments[rand.nextInt(6)]++;
                caster.fragments[rand.nextInt(6)]++;
            }
            return input;
        });
        customData = new double[]{1};
        stacking = true;
    }

    public Scrap setScrap(double scrap) {
        customData[0] = scrap;
        return this;
    }
}
