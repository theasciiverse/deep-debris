package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Boundless;
import debris.cube.ability.Mortality;
import debris.cube.ability.Nomad;
import debris.cube.ability.Reactive;

import java.util.ArrayList;
import java.util.List;

public class CosmicRay extends Cube {
    public CosmicRay() {
        super("cosmic_ray", "~", 1F, 1F, CubeCategory.TOKEN, (byte)40, 3, 1, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                        new Reactive().setSelfToxins(30),
                        new Boundless().setTicksUntilMove((short)(Game.second/5)),
                        new Nomad().setMemory((short)20),
                        new Mortality().setLifespan((short)(Game.second*10))
                )));
        opaque = false;
        factions.add(2);
        factions.add(16);
    }
}
