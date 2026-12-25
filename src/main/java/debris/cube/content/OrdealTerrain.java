package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ordeal;
import debris.cube.ability.WorldTerrain;

import java.util.ArrayList;
import java.util.List;

public class OrdealTerrain extends Cube {
    public OrdealTerrain() {
        super("ordeal_terrain", "▦", 0F, 0F, CubeCategory.UNIQUE, (byte)1, 250, 0, 100, 50, 0, 50,
                new ArrayList<>(List.of(
                        new Ordeal(), new WorldTerrain()
                )));
    }
}
