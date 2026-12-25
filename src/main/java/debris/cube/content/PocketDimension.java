package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Vacuum;

import java.util.ArrayList;
import java.util.List;

public class PocketDimension extends Cube {
    public PocketDimension() {
        super("pocket_dimension", "꥟", 12f, 12f, CubeCategory.FEATURE, (byte)5, 15, 7, 0, 5, 3, 0,
                new ArrayList<>(List.of(
                        new Vacuum()
                )));
        opaque = false;
        factions.add(3);
    }
}
