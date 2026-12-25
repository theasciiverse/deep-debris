package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class Paper extends Cube {
    public Paper() {
        super("paper", "⎎", 1f, 1f, CubeCategory.TERRAIN, (byte)35, 2, 0, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Thorns()
        )));
        factions.add(3);
    }
}
