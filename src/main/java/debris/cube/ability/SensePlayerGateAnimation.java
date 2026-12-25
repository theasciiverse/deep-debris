package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class SensePlayerGateAnimation extends Ability {
    public SensePlayerGateAnimation() {
        super("sense_player_gate_animation", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[0]++;
                    if(ability.customData[0] >= ability.customData[1]) {
                        Ability parent = ability.parent;
                        if(parent instanceof SensePlayerGate && parent.hiddenData[0] == 1) { //Enabled
                            caster.tile = "Ջ";
                        } else { //Disabled
                            caster.tile = "Զ";
                        }
                        ability.customData[0] = 0;
                    }
                    return input;
                });
        customData = new double[]{0, (double)(Game.second/5)}; //Ticker and threshold respectively.
        special = true;
    }
}
