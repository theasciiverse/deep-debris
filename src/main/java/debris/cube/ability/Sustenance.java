package debris.cube.ability;

import debris.cube.LocalEvent;

public class Sustenance extends Ability {
    public Sustenance() {
        super("sustenance", LocalEvent.BeforeCubeAboveChangesHealth,
                (caster, culprit, eventCube, world, ability, input) -> {
                        if(input>0) {
                            return input+ability.customData[0];
                        } else {return input;}
                });
        customData = new double[]{1};
    }

    public Sustenance setExtraHeal(double extraHeal) {
        customData[0] = extraHeal;
        return this;
    }
}
