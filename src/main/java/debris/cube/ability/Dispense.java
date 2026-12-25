package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.LifeOrb;
import debris.world.CreationType;
import debris.world.event.WorldEvent;

import java.util.List;

public class Dispense extends Ability {
    public Dispense() {
        super("dispense", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                String charge = "Charge";
                double formerCharge = caster.customData.getDouble(charge);
                int abovePos = world.getCubePos(caster)+world.area;
                List<Cube> aboveCubes = world.cubes.get(abovePos);
                if(formerCharge >= ability.customData[2] && (aboveCubes == null || aboveCubes.size() < world.MAXIMUM_4D)) {
                    caster.customData.put(charge, formerCharge-ability.customData[2]);
                    ability.makeAbilitySoundRequest(world);
                    world.createCube(new LifeOrb(), abovePos, false, caster, CreationType.CUBE);
                }
            }
            return input;
        });
        //Start tick, tick threshold, Charge to activate, and *displayed* Charge capacity, respectively.
        customData = new double[]{0, (int)(Game.second*2.5), 30, 50};
        addComplement(new Wirable().setCapacity(customData[3]));
    }

    public Dispense setChargeLoss(short chargeLoss) {
        customData[1] = chargeLoss;
        return this;
    }

    public Dispense setCapacity(short capacity) {
        customData[2] = capacity;
        complements.get(0).customData[0] = capacity;
        return this;
    }
}
