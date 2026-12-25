package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Mobile;
import debris.cube.ability.Pure;
import debris.cube.ability.Retort;

import java.util.ArrayList;
import java.util.List;

public class Bard extends Cube {
    public Bard() {
        super("bard", "ԓ", 6F, 6F, CubeCategory.TERRAIN, (byte)8, 6, 0, 0, 2, 2, 0, new ArrayList<>(List.of(
                new Retort(),
                new Pure(),
                new Mobile().setTicksUntilMove((short)(Game.second*6)),
                new Weight().setHover((short)1)
        )));
        factions.add(3);
    }
}
