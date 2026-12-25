package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.UnlinkedDualTeleport;

import java.util.ArrayList;
import java.util.List;

public class DualTeleporter extends Cube {
    public DualTeleporter() {
        super("dual_teleporter", "ȫ", 16F, 16F, CubeCategory.CRAFTONLY, (byte)-45, 27, 5, 0, 10, 10, 2,
                new ArrayList<>(List.of(
                        new UnlinkedDualTeleport()
                )));
        opaque = false;
    }
}
