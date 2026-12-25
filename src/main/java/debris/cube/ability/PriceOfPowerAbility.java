package debris.cube.ability;

import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class PriceOfPowerAbility extends Ability {
    public PriceOfPowerAbility() {
        super("price_of_power", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
                    if(below != null && !below.isEmpty()) {
                        Cube target = below.get(below.size()-1);
                        target.addAbility(new Strength(), caster, false);
                        Ability strength = AbilityMethods.findAbilityInCube("strength", target);
                        if(strength != null) {
                            target.addAbility(new Curse().setCurse(strength.customData[0]), caster, false);
                        }
                    }
                    return input;
                });
    }
}
