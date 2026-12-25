package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class EngineGravityAnimation extends Ability {
    public EngineGravityAnimation() {
        super("engine_gravity_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        Ability parent = ability.parent;
                        if(parent instanceof EngineGravityAbility && parent.hiddenData[0] == 1) {
                            switch((int)ability.customData[2]) {
                                case 0:
                                    caster.tile = "✣";
                                    break;
                                case 1, 2:
                                    caster.tile = "✤";
                                    break;
                                case 3:
                                    ability.makeAbilitySoundRequest(world);
                                    caster.tile = "✣";
                                    break;
                                case 4:
                                    caster.tile = "✥";
                                    break;
                                case 5:
                                    caster.tile = "✢";
                                    break;
                            }
                        } else {
                            caster.tile = "✢";
                        }

                        ability.customData[0] = 0;

                        if(ability.customData[2] > 4) {
                            ability.customData[2] = 0;
                        } else {
                            ability.customData[2]++;
                        }
                    }
                    return input;
                });
        customData = new double[]{0, (double)(Game.second/3), 0}; //Ticker, threshold, and iteration, respectively.
        special = true;
    }
}
