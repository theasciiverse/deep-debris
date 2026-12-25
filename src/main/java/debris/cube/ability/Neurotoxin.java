package debris.cube.ability;

import debris.cube.LocalEvent;


public class Neurotoxin extends Ability {
    public Neurotoxin() {
        super("neurotoxin", LocalEvent.AfterThisDamages,
                (caster, culprit, eventCube, world, ability, input) -> {
                    if(caster == culprit || AbilityMethods.isAlly(caster, culprit)) {return input;}

                    culprit.addAbility(new Atrophy().setWeakness(ability.customData[0]), caster, false);
                    return input;
                });
        customData = new double[]{2};
        stacking = true;
    }

    public Neurotoxin setAtrophy(double atrophy) {
        customData[0] = atrophy;
        return this;
    }
}
