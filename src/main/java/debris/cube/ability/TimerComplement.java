package debris.cube.ability;

import debris.world.event.WorldEvent;

public class TimerComplement extends Ability {
    public TimerComplement() {
        super("timer_complement", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    Ability parent = ability.parent;
                    if(parent != null && ability.parent.customData.length > 3) {
                        parent.customData[1]++; //Increment timer.
                        if(parent.customData[1] > parent.customData[2]) {
                            parent.customData[1] = 0; //Reset timer.
                            parent.customData[2] += parent.customData[3]; //Upgrade timer.
                            parent.customData[0]++; //Update target value.
                        }
                    }
                    return input;
                });
        //Assumes parent customData in the order of: value, start tick, end tick, end tick increment.
        special = true;
    }
}
