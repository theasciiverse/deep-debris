package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldFracture;

import java.util.ArrayList;
import java.util.List;

public class OrdealFracture extends Cube {
    public OrdealFracture() {
        super("ordeal_fracture", "✶", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 250, 0, 0, 50, 100, 100,
                new ArrayList<>(List.of(
                        new WorldFracture(),
                        new Ordeal()
                )));
    }
}
