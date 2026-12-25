package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Player;
import debris.world.event.WorldEvent;

import java.util.List;

public class SensePlayerGate extends Ability {
    public SensePlayerGate() {
        super("sense_player_gate", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[1]++; //Increment timer.
            if(ability.customData[1] == ability.customData[2]) { //Every second, by default.

                //Detect Player.
                List<List<Cube>> cubeLists = AbilityMethods.getCubeListsAtLayer(world, caster.z);
                List<Cube> cubeList = AbilityMethods.extractCubesFromCubeLists(cubeLists);
                boolean valid = false;
                for(Cube cube : cubeList) {
                    if(cube instanceof Player) {
                        valid = true;
                        break;
                    }
                }

                if(valid) {
                    ability.hiddenData[0] = 1; //Enable animation.
                    AbilityMethods.genericTransferChargeLowest(world, caster, ability, 1, true);
                } else {
                    ability.hiddenData[0] = 0; //Disable animation.
                }

                //Reset timer.
                ability.customData[1] = 0;
            }
            return input;
        });
        hiddenData = new double[]{0};
        customData = new double[]{1, 0, (double)(Game.second/5)}; //Capacity (displayed, should be acquired from Wirable).
        addComplement(new Wirable().setCapacity(customData[0]));
        common = true;
    }

    public SensePlayerGate setTransferRate(short transferRate) {
        customData[2] = transferRate;
        return this;
    }

    public SensePlayerGate setCapacity(short capacity) {
        customData[0] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
