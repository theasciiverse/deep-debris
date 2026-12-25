package debris.cube.ability;

import debris.cube.LocalEvent;

public class LongFall extends Ability {
    public LongFall() {
        super("long_fall", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(input == 1) {
                        caster.z += (short)ability.customData[0];
                    }
                    return input;
                });
        customData = new double[]{8};
    }

    public LongFall setFall(short fall) {
        customData[0] = fall;
        return this;
    }
}
