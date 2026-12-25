package debris.cube.ability;

import debris.Game;
import debris.cube.LocalEvent;
import debris.cube.content.Heart;
import debris.world.CreationType;

public class Loved extends Ability {
    public Loved() {
        super("loved", LocalEvent.AfterThisDies,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPos = world.getCubePos(caster);

                    for(int i = 0; i < ability.customData[0]; i++) {
                        Heart newCube = new Heart();
                        world.createCube(newCube, worldPos, false, caster, CreationType.CUBE);
                    }

                    return input;
                });
        customData = new double[]{0, 0, Game.second*60, Game.second*60}; //Initial packing, start tick, end tick, tick increment per success
        addComplement(new TimerComplement());
    }

    public Loved setInitialPacking(int packing) {
        customData[0] = packing;
        return this;
    }

    public Loved setInitialEndTick(int initialEndTick) {
        customData[2] = initialEndTick;
        return this;
    }

    public Loved setSuccessIncrement(int increment) {
        customData[3] = increment;
        return this;
    }

}
