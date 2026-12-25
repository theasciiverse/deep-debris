package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Drop;
import debris.cube.ability.TunnelUpDown;

import java.util.ArrayList;
import java.util.List;

public class Shaft extends Cube {
    public Shaft() {
        super("shaft", "⨿", 9F, 9F, CubeCategory.TERRAIN, (byte)35, 8, 5, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Drop(),
                        new TunnelUpDown()
                )));
        opaque = false;
        factions.add(3);
    }
}
