package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Quake extends Ability {
    public Quake() {
        super("quake", LocalEvent.AfterThisCreates,
                (caster, culprit, eventCube, world, ability, input) -> {
                    final int worldPosBelow = world.getCubePos(caster)-world.area;
                    List<List<Cube>> targetCubes = new ArrayList<>(Arrays.stream(AbilityMethods.getCardinalCubes(worldPosBelow, world)).toList());
                    targetCubes.add(world.cubes.get(worldPosBelow));

                    for(List<Cube> adjCubeList : targetCubes) {
                        if(adjCubeList != null && !adjCubeList.isEmpty()) {
                            for(Cube adj : new ArrayList<>(adjCubeList)) {
                                adj.addAbility(new Prone().setDuration((int)ability.customData[0]), caster, false);
                                adj.damage(ability.customData[1], caster, false);
                                adj.damage(ability.customData[1], caster, false);
                            }
                        }
                    }
                    return input;
                });
        customData = new double[]{Game.second*19, 1};
    }

    public Quake setDuration(int duration) {
        customData[0] = duration;
        return this;
    }

    public Quake setDamage(int damage) {
        customData[1] = damage;
        return this;
    }
}
