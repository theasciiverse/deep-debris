package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldFrozen;

import java.util.ArrayList;
import java.util.List;

public class OrdealFrost extends Cube {
    public OrdealFrost() {
        super("ordeal_frost", "❅", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 250, 0, 0, 50, 100, 100,
                new ArrayList<>(List.of(
                        new Ordeal(),
                        new WorldFrozen()
                )));
    }
}
