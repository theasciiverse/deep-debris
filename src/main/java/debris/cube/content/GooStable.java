package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class GooStable extends Cube {
    public GooStable() {
        super("goo_stable", "æ", 5F, 10F, CubeCategory.TERRAIN, (byte)17, 7, 2, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Nanobots(),
                        new Engulf().setDamage(2)
        )));
        opaque = false;
        factions.add(1);
        factions.add(41);
    }
}
