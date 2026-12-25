package debris.cube.ability;

import debris.cube.LocalEvent;

public class Wirable extends Ability {
    public Wirable() {
        super("wirable", LocalEvent.Nothing, (caster, culprit, eventCube, world, ability, input) -> input);
        customData = new double[]{2}; //Default capacity.
        special = true;
    }

    public Wirable setCapacity(double capacity) {
        customData[0] = capacity;
        return this;
    }

    public double getCapacity() {
        return customData[0];
    }
}
