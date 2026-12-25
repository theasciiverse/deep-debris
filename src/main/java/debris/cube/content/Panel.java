package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Vitrine;

import java.util.ArrayList;
import java.util.List;

public class Panel extends Cube {
    public Panel() {
        super("panel", "⁁", 4f, 4f, CubeCategory.TERRAIN, (byte)67, 5, 0, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Vitrine().setStacks(4)
                )));
        factions.add(3);
    }
}
