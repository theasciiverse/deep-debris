package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Wildfire extends Cube {
    public Wildfire() {
        super("wildfire", "✺", 1F, 1F, CubeCategory.VOLATILE, (byte)-33, 4, 1, 1, 2, 0, 0,
                new ArrayList<>(List.of(
                        new Blazing(),
                        new Climbing(),
                        new Melee().setTicksUntilDamage(Game.second),
                        new Bore().setDamage(2),
                        new Asphyxiate().setDamage(2),
                        new Mortality().setLifespan((short)(Game.second*8))
            )));
        opaque = false;
        factions.add(16);
    }
}
