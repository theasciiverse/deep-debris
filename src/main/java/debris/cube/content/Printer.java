package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.LongFall;
import debris.cube.ability.Print;

import java.util.ArrayList;
import java.util.List;

/**
 * Every thirty seconds, loses all abilities except this and mobile, and gains one instance of every ability in the
 * cubes cardinally and vertically surrounding it.
 */
public class Printer extends Cube {
    public Printer() {
        super("printer", "⎙", 10F, 10F, CubeCategory.VOLATILE, (byte)5, 13, 0, 8, 5, 0, 5,
                new ArrayList<>(List.of(
                        new Print(),
                        new LongFall().setFall((short)1),
                        new AlwaysFaction().setFaction(63)
                )));
        factions.add(2);
    }
}
