package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldAtmosphere;

import java.util.ArrayList;
import java.util.List;

public class OrdealAtmosphere extends Cube {
    public OrdealAtmosphere() {
        super("ordeal_atmosphere", "⌯", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 200, 0, 100, 50, 0, 50,
                new ArrayList<>(List.of(
                        new Ordeal(),
                        new WorldAtmosphere()
                )));
    }
}
