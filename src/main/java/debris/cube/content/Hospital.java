package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Hospital extends Cube {
    public Hospital() {
        super("hospital", "℞", 7F, 7F, CubeCategory.VOLATILE, (byte)1, 15, 0, 0, 4, 10, 0, new ArrayList<>(List.of(
                new Hospitalize()
        )));
        factions.add(3);
    }
}
