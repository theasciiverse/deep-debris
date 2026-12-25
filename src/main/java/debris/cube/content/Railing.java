package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.TunnelWestEast;

public class Railing extends Cube {
    public Railing() {
        super("railing", "ʭ", 8F, 8F, CubeCategory.TERRAIN, (byte)40, 6, 4, 0, 0, 0, 0, new TunnelWestEast());
        opaque = false;
        factions.add(3);
    }
}
