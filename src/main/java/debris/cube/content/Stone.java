package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;

public class Stone extends Cube {
    public Stone() {
        super("stone", "ⵌ", 5F, 5F, CubeCategory.TERRAIN, (byte)80, (byte)3, (byte)0, (byte)0, (byte)0, (byte)0,
                (byte)0);
    }
}
