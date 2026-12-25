package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class InfuseExtraHp extends Ability {
    public InfuseExtraHp() {
        super("infuse_extra_hp", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                Cube target = below.get(below.size()-1);
                if(world.isOfficialPlayer(target) || target == world.playerTether) {return input;}
                target.addAbility(new Invigoration().setTotalHealing(ability.customData[0]).setRate(ability.customData[1]), caster, false);
            }
            return input;
        });
        customData = new double[]{3, Game.second};
    }

    public InfuseExtraHp setTotalHealing(double totalHealing) {
        customData[0] = totalHealing;
        return this;
    }

    public InfuseExtraHp setRate(double rate) {
        customData[1] = rate;
        return this;
    }

}
