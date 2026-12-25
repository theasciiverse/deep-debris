package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Snag;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class Thorn extends Cube {
    public Thorn() {
        super("thorn", "ᚦ", 5F, 5F, CubeCategory.FEATURE, (byte)75, 7, 3, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Thorns(), new Snag()
        )));
        opaque = false;
        factions.add(1);
    }
}
