package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Curse;

import java.util.ArrayList;
import java.util.List;

public class Pseudocube extends Cube {
    public Pseudocube() {
        super("pseudocube", "⛶", 1f, 1f, CubeCategory.TERRAIN, (byte)80, 0, 0, 0, 1, 0, 0, new ArrayList<>(List.of(
                new Curse()
        )));
        opaque = false;
        factions.add(2);
    }
}
