package debris.cube.ability;

import debris.cube.LocalEvent;

public class AlwaysFaction extends Ability {
    public AlwaysFaction() {
        super("always_faction", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    caster.addInitialFaction((int)ability.customData[0]);
                    return input;
                });
        customData = new double[]{0};
        common = true;
    }

    public AlwaysFaction setFaction(int faction) {
        customData[0] = faction;
        return this;
    }
}
