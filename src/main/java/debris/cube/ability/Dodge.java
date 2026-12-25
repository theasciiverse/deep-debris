package debris.cube.ability;

import debris.cube.LocalEvent;

public class Dodge extends Ability {
    public Dodge() {
        super("dodge", LocalEvent.BeforeThisDamages,
                (caster, culprit, eventCube, world, ability, input) ->
                        world.rand.nextInt(100) < ability.customData[0] ? 0 : input);
        customData = new double[]{15};
    }

    public Dodge setDodge(double dodge) {
        customData[0] = dodge;
        return this;
    }
}
