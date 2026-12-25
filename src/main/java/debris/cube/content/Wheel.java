package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Wheel extends Cube {
    public Wheel() {
        super("wheel", "☸", 9F, 9F, CubeCategory.FEATURE, (byte)6, 10, 4, 0, 6, 0, 0, new ArrayList<>(List.of(
                new Skirmish()
        )));
        factions.add(2);
    }
}
