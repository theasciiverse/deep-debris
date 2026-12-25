package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;

public class Rock extends Cube {
    public Rock() {
        super("rock", "⌗", 2F, 2F, CubeCategory.TERRAIN, (byte)120, (byte)1, (byte)0, (byte)0, (byte)0, (byte)0,
                (byte)0);
    }
}
