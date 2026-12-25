package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Concoction;

import java.util.ArrayList;
import java.util.List;

public class MysteryVile extends Cube {
    public MysteryVile() {
        super("mystery_vile", "⩐", 1F, 1F, CubeCategory.VOLATILE, (byte)-36, 15, 0, 5, 9, 0, 1, new ArrayList<>(List.of(
                new Concoction()
        )));
        opaque = false;
        factions.add(3);
    }
}
