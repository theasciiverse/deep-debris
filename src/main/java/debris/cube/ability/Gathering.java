package debris.cube.ability;

import debris.cube.LocalEvent;
import org.apache.commons.rng.RestorableUniformRandomProvider;

public class Gathering extends Ability {
    public Gathering() {
        super("gathering", LocalEvent.AfterThisKills, (caster, culprit, eventCube, world, ability, input) -> {
            RestorableUniformRandomProvider rand = world.rand;
            for(int i = 0; i < caster.fragments.length; i++) {
                for(int i2 = 0; i2 < eventCube.fragments[i]; i2++) {
                    caster.fragments[i] += rand.nextInt(2);
                }
            }
            eventCube.setFragments(new int[]{0, 0, 0, 0, 0, 0});
            return input;
        });
        playerMayRemove = false;
        common = true;
    }
}
