package debris.cube.ability;

import debris.cube.LocalEvent;

public class ArrowAnimation extends Ability {
    public ArrowAnimation() {
        super("arrow_animation", LocalEvent.BeforeThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    boolean useWitheredArrow = AbilityMethods.isAbilityContainedInCube("necrotic", caster);
                    //noinspection PatternVariableHidesField
                    if(ability.parent instanceof Projectile parent) {
                        int currentHighest = 0;
                        int currentHighestIndex = 0;
                        double reusable;
                        for(int i = 3; i < parent.customData.length; i++) {
                            reusable = parent.customData[i];
                            if(Math.abs(parent.customData[i]) > Math.abs(currentHighest)) {
                                currentHighest = (int)reusable;
                                currentHighestIndex = i;
                            }
                        }

                        switch(currentHighestIndex) {
                            case 3:
                                if(currentHighest > 0) {
                                    caster.tile = useWitheredArrow ? "⇻" : "↦";
                                } else {
                                    caster.tile = useWitheredArrow ? "⇺" : "↤";
                                }
                                break;
                            case 4:
                                if(currentHighest > 0) {
                                    caster.tile = useWitheredArrow ? "⇞" : "↥";
                                } else {
                                    caster.tile = useWitheredArrow ? "⇟" : "↧";
                                }
                                break;
                            case 5:
                                if(currentHighest > 0) {
                                    caster.tile = useWitheredArrow ? "↾" : "⇡";
                                } else {
                                    caster.tile = useWitheredArrow ? "⇃" : "⇣";
                                }
                                break;
                        }
                    }
                    return input;
                });
        special = true;
    }
}
