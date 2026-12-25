package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Redirect;

import java.util.ArrayList;
import java.util.List;

public class Funnel extends Cube {
    public Funnel() {
        super("funnel", "⋏", 5F, 5F, CubeCategory.TERRAIN, (byte)15, 7, 6, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Redirect()
                )));
        factions.add(3);
    }
}
