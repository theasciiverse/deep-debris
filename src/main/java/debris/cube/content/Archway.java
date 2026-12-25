package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Conceal;
import debris.cube.ability.TunnelNorthSouth;

import java.util.ArrayList;
import java.util.List;

public class Archway extends Cube {
    public Archway() {
        super("archway", "⛩", 6F, 6F, CubeCategory.TERRAIN, (byte)15, 8, 7, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Conceal(),
                        new TunnelNorthSouth()
                )));
        opaque = false;
        factions.add(3);
    }
}
