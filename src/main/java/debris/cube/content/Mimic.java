package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Assimilation;
import debris.cube.ability.Weight;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

/**
 * Every thirty seconds, loses all abilities except this and mobile, and gains one instance of every ability in the
 * cubes cardinally and vertically surrounding it.
 */
public class Mimic extends Cube {
    public Mimic() {
        super("mimic", "ϗ", 12F, 24F, CubeCategory.VOLATILE, (byte)-19, 30, 5, 0, 20, 0, 5, new ArrayList<>(List.of(
                new Assimilation(), new Mobile().setTicksUntilMove((short)(Game.second*45)),
                new Weight().setHover((short)2))));
        factions.add(2);
    }
}
