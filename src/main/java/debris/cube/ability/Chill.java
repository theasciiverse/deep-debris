package debris.cube.ability;

import debris.Game;
import debris.cube.LocalEvent;

public class Chill extends Ability {
    public Chill() {
        super("chill", LocalEvent.AfterCubeEntersAboveThis,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(AbilityMethods.isAbilityContainedInCube("liquid", eventCube)
                            && !AbilityMethods.isAbilityContainedInCube("freezing", eventCube)) {
                        eventCube.addAbility(new Freezing().setDelay((short)ability.customData[0]), caster, false);
                    }
                    return input;
                });
        customData = new double[]{Game.second*11};
    }

    public Chill setTimeUntilFreeze(short freezeTimer) {
        customData[0] = freezeTimer;
        return this;
    }
}
