package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Immobile;

import java.util.ArrayList;
import java.util.List;

public class Anchor extends Cube {
    public Anchor() {
        super("anchor", "⍖", 25F, 25F, CubeCategory.TERRAIN, (byte)7, 22, 4, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Immobile()
        )));
        factions.add(3);
    }
}
