package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Sting;
import debris.cube.ability.Weight;
import debris.cube.ability.Mobile;
import debris.cube.ability.Mortality;

import java.util.ArrayList;
import java.util.List;

public class Bee extends Cube {
    public Bee() {
        super("bee", "➻", 1F, 1F, CubeCategory.TOKEN, (byte)-30, 0, 0, 0, 0, 1, 0,
                new ArrayList<>(List.of(
                        new Sting(),
                        new Weight().setHover((short)7),
                        new Mobile().setTicksUntilMove((short)(Game.second*2)),
                        new Mortality().setLifespan((short)(Game.second*30))
                )));
        opaque = false;
        factions.add(1);
    }
}
