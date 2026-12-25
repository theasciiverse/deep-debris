package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.FrozenSolid;
import debris.cube.ability.SolidWater;

import java.util.ArrayList;
import java.util.List;

public class Ice extends Cube {
    public Ice() {
        super("ice", "❄", 4F, 4F, CubeCategory.TERRAIN, (byte)-60, 5, 0, 1, 3, 0, 0, new ArrayList<>(List.of(
                new FrozenSolid(),
                new SolidWater()
        )));
        factions.add(2);
    }
}
