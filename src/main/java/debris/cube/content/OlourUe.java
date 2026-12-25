package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.Liquid;

import java.util.ArrayList;
import java.util.List;

public class OlourUe extends Cube {
    public OlourUe() {
        super("olour_ue", "∎", 3F, 3F, CubeCategory.FEATURE, (byte)24, 7, 1, 0, 5, 1, 0, new ArrayList<>(List.of(
                new Addon(),
                new Liquid()
        )));
        opaque = false;
        factions.add(0);
        factions.add(41);
    }
}
