package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Splintering;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class Plank extends Cube {
    public Plank() {
        super("plank", "▭", 12F, 12F, CubeCategory.TERRAIN, (byte)5, 12, 8, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Splintering().setSplinters(3),
                        new Thorns()
                )));
    }
}
