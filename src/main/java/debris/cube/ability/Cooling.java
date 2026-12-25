package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.content.Obsidian;
import debris.world.CreationType;
import debris.world.World;
import debris.world.event.WorldEvent;

public class Cooling extends Ability {
    public Cooling() {
        super("cooling", WorldEvent.EveryTick, (caster, culprit, eventCube, world, ability, input) -> {
            ability.customData[0]++;
            if(ability.customData[0] >= ability.customData[1]) {
                ability.customData[0] = 0;

                ((Cooling)ability).cool(world, caster);
            } else {
                String charge = "Charge";
                double formerCharge = caster.customData.getDouble(charge);

                if(formerCharge > 0) {
                    ((Cooling)ability).cool(world, caster);
                }
            }
            return input;
        });
        customData = new double[]{0, Game.second}; //Ticker, time threshold.
        addComplement(new Wirable().setCapacity(1));
    }

    public Cooling setTimer(short timer) {
        customData[1] = timer;
        return this;
    }

    public void cool(World world, Cube caster) {
        world.createCube(new Obsidian(), world.toMap(caster.x, caster.y, caster.z), false, caster, CreationType.CUBE);
        world.killCube(caster, caster, true);
    }
}
