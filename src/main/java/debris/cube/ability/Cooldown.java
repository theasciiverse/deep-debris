package debris.cube.ability;

import debris.Game;
import debris.world.event.WorldEvent;

public class Cooldown extends Ability {
    public Cooldown() {
        super("cooldown", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> { //Every second, by default
                    if(ability.parent == null) {return input;} //This ability should always be a complement.
                    boolean readied = ability.parent.customData[(int)ability.customData[2]] == 1;
                    boolean shouldReady = ability.customData[0] == ability.customData[1];
                    boolean shouldReset = shouldReady && !readied && ability.customData[3] == 1;
                    if(shouldReset) { //Reset cooldown if this timer is maxed, and we have readied it once before,
                        // yet the value on the parent is set back to 0.
                        ability.customData[3] = 0;
                        ability.parent.customData[(int)ability.customData[2]] = 0;
                    } else if(!readied) {
                        if(shouldReady) { //Ready ability if timer is sufficient.
                            ability.parent.customData[(int)ability.customData[2]] = 1;
                        } else {ability.customData[0]++;} //Increment timer.
                    }
                    return input;
                });
        customData = new double[]{0, Game.second, 0, 0}; //First two indexes are timer. 2 is array index to set. 3 is
        // the readied-before tracker.
        special = true;
        common = true;
    }

    public Cooldown setTimer(short timeInTicks) {
        customData[1] = timeInTicks;
        return this;
    }

    public Cooldown setCustomDataArrayIndexToSet(short toSet) {
        customData[2] = toSet;
        return this;
    }
}
