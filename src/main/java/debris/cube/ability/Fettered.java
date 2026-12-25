package debris.cube.ability;

import debris.cube.LocalEvent;

public class Fettered extends Ability {
    public Fettered() {
        super("fettered", LocalEvent.BeforeThisMoves,
                (caster, culprit, eventCube, world, ability, input) ->
                        world.rand.nextInt(100) < ability.customData[0] ? world.getCubePos(caster) : input);
        customData = new double[]{20};
        playerMayRemove = false;
    }

    public Fettered setChance(double chance) {
        customData[0] = chance;
        return this;
    }
}
