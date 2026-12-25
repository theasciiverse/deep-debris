package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Chaos;

import java.util.ArrayList;
import java.util.List;

public class Surprise extends Cube {
    public Surprise() {
        super("surprise", "⍰", 3F, 3F, CubeCategory.VOLATILE, (byte)-120, 55, 0, 0, 0, 0, 55,
                new ArrayList<>(List.of(
                        new Chaos()
                )));
    }
}
