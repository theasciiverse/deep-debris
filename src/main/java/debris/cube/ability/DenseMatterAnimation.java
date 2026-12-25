package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.DenseMatter;
import debris.world.event.WorldEvent;

public class DenseMatterAnimation extends Ability {
    public DenseMatterAnimation() {
        super("dense_matter_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        Cube cubeCaster = ability.cubeCaster;
                        Ability parent = ability.parent;
                        String charge = "Charge";
                        if(cubeCaster instanceof DenseMatter && parent instanceof Supersaturation) {
                            if(cubeCaster.customData.getDouble(charge) >= parent.customData[1]) { ///Powered
                                caster.tile = "⏺";
                            } else { //Unpowered
                                caster.tile = "◎";
                            }
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, (double)(Game.second/5)}; //Ticker and threshold respectively.
        special = true;
    }
}
