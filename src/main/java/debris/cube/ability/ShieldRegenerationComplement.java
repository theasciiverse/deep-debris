package debris.cube.ability;

import debris.world.event.WorldEvent;

public class ShieldRegenerationComplement extends Ability {
    public ShieldRegenerationComplement() {
        super("shield_complement", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    //Validate and get parent.
                    double[] pData;
                    if(ability.parent instanceof Shield shield) {
                        pData = shield.customData;
                    } else {return input;}

                    //Do stuff.
                    pData[0]++;
                    if(pData[0] >= pData[1]) { //Every second, by default
                        pData[0] = 0;

                        //Increment shield, but ensure it doesn't exceed maximum.
                        pData[2] = Math.min(pData[2]+1, pData[3]);
                    }
                    return input;
                });
        special = true;
    }
}
