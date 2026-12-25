package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;

import java.util.ArrayList;
import java.util.List;

public class Dummy extends Cube {
    public Dummy() {
        super("dummy", "&", 9f, 9f, CubeCategory.FEATURE, (byte)34, 9, 5, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                        new Melee().setTicksUntilDamage((short)(Game.second*2)).setDamage(3),
                        new Weight().setHover((short)0)
                )));
        factions.add(3);
    }
}
