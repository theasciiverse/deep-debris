package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Suspend;

import java.util.ArrayList;
import java.util.List;

public class Scarecrow extends Cube {
    public Scarecrow() {
        super("scarecrow", "⁋", 6f, 6f, CubeCategory.VOLATILE, (byte)7, 15, 0, 0, 9, 5, 1,
                new ArrayList<>(List.of(
                        new Suspend()
                )));
        factions.add(1);
        factions.add(3);
    }
}
