package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.world.event.WorldEvent;

import java.util.ArrayList;
import java.util.List;

public class Asphyxiate extends Ability {
    public Asphyxiate() {
        super("asphyxiate", WorldEvent.EveryTick,
                (caster, culprit, eventCube, world, ability, input) -> {
                    ability.customData[1]++;
                    if(ability.customData[1] >= ability.customData[2]) {
                        ability.customData[1] = 0;
                        List<Cube> originalCubes = world.cubes.get(world.getCubePos(caster));
                        if(originalCubes == null) {return input;}
                        List<Cube> cubes = new ArrayList<>(originalCubes);
                        cubes.forEach(o -> {
                            if(!AbilityMethods.isAlly(caster, o)) {
                                o.damage(ability.customData[0], caster, false);
                            }
                        });
                    }
                    return input;
                });
        customData = new double[]{1, 0, Game.second};
        common = true;
    }

    public Asphyxiate setDamage(double damage) {
        customData[0] = damage;
        return this;
    }

    public Asphyxiate setTicksUntilDamage(short ticks) {
        customData[2] = ticks;
        return this;
    }
}
