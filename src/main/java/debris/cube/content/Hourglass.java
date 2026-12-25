package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Rush;

import java.util.ArrayList;
import java.util.List;

public class Hourglass extends Cube {
    public Hourglass() {
        super("hourglass", "⧗", 9F, 9F, CubeCategory.FEATURE, (byte)5, 16, 14, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                        new Rush()
                )));
        factions.add(3);
    }
}
