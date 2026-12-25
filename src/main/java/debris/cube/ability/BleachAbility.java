package debris.cube.ability;

import debris.Game;
import debris.cube.Cube;
import debris.cube.LocalEvent;

import java.util.List;

public class BleachAbility extends Ability {
    public BleachAbility() {
        super("bleach", LocalEvent.AfterThisCreates, (caster, culprit, eventCube, world, ability, input) -> {
            List<Cube> below = world.cubes.get(world.getCubePos(caster)-world.area);
            if(below != null && !below.isEmpty()) {
                List<String> cures = List.of("withering", "curse", "fettered", "strength", "extra_life", "healing", "invigoration");
                for(Cube target : below) {
                    for(String cure : cures) {
                        target.removeAllAbility(cure, caster, false);
                    }
                }
            }
            return input;
        });
        customData = new double[]{2, Game.second*20};
    }
}
