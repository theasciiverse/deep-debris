package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Asphyxiate;
import debris.cube.ability.Melee;
import debris.cube.ability.Mortality;

import java.util.ArrayList;
import java.util.List;

public class Flame extends Cube {
    public Flame() {
        super("flame", "♨", 1F, 1F, CubeCategory.TOKEN, (byte)45, 1, 1, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Asphyxiate().setDamage((short)2),
                        new Melee().setTicksUntilDamage(Game.second),
                        new Mortality().setLifespan((short)(Game.second*3))
                )));
        opaque = false;
        factions.add(2);
    }
}
