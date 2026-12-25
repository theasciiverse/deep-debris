package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.Brand;

import java.util.ArrayList;
import java.util.List;

public class CurseBrand extends Cube {
    public CurseBrand() {
        super("curse_brand", "®", 1F, 1F, CubeCategory.CRAFTONLY, (byte)68, 2, 0, 0, 0, 1, 0, new ArrayList<>(List.of(
                new Addon(), new Brand()
        )));
        factions.add(0);
    }
}
