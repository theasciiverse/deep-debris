package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Compressed;
import debris.cube.ability.Weight;
import debris.cube.ability.Mobile;
import debris.cube.ability.Trapping;

import java.util.ArrayList;
import java.util.List;

public class Ooze extends Cube {
    public Ooze() {
        super("ooze", "֊", 5f, 5f, CubeCategory.TERRAIN, (byte)45, 3, 0, 2, 0, 0, 0, new ArrayList<>(List.of(
                new Compressed().setPacking(4), new Trapping().setStrength(85),
                new Mobile().setTicksUntilMove((short)1500), new Weight().setHover((short)0)
        )));
        opaque = false;
        factions.add(1);
    }
}
