package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Sunflower;
import debris.world.event.WorldEvent;

public class SunflowerAnimation extends Ability {
    public SunflowerAnimation() {
        super("sunflower_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        Cube cubeCaster = ability.cubeCaster;
                        Ability parent = ability.parent;
                        if(cubeCaster instanceof Sunflower && parent instanceof Maturation) {
                            Ability possibleScrap = AbilityMethods.findAbilityInCube("scrap", caster);
                            if(possibleScrap instanceof Scrap) {
                                if(possibleScrap.customData[0] < parent.customData[3]/2) {
                                    caster.tile = "„";
                                } else if(possibleScrap.customData[0] < parent.customData[3]) {
                                    caster.tile = "ϒ";
                                } else { //Full
                                    caster.tile = "⚘";
                                }
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, (double)(Game.second/2)}; //Ticker and threshold respectively.
        special = true;
    }
}
