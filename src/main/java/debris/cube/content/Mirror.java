package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Reflect;

import java.util.ArrayList;
import java.util.List;

public class Mirror extends Cube {
    public Mirror() {
        super("mirror", "ᚖ", 3F, 3F, CubeCategory.TERRAIN, (byte)-4, 4, 1, 0, 2, 1, 0, new ArrayList<>(List.of(
                new Reflect().setCapacity(4)
        )));
        factions.add(3);
    }
}
