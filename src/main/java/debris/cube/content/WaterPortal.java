package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.WaterTorrent;

import java.util.ArrayList;
import java.util.List;

public class WaterPortal extends Cube {
    public WaterPortal() {
        super("water_portal", "ơ", 8f, 8f, CubeCategory.VOLATILE, (byte)35, 17, 3, 12, 0, 2, 0, new ArrayList<>(List.of(
                new WaterTorrent())));
        opaque = false;
        factions.add(2);
        factions.add(41);
    }
}
