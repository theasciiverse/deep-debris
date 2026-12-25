package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class DarkMatter extends Cube {
    public DarkMatter() {
        super("dark_matter", "¡", 3F, 3F, CubeCategory.FEATURE, (byte)31, 8, 3, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Burrow(), new Swap(), new Mortality().setLifespan((short)(Game.second*5))
        )));
        opaque = false;
        factions.add(2);
    }
}
