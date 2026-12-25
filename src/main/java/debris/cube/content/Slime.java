package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Engulf;
import debris.cube.ability.Hanging;

import java.util.ArrayList;
import java.util.List;

public class Slime extends Cube {
    public Slime() {
        super("slime", "ᶉ", 8f, 8f, CubeCategory.TERRAIN, (byte)2, 8, 5, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Hanging(),
                        new Engulf().setDamage(4)
                )));
        opaque = false;
        factions.add(3);
        factions.add(41);
    }
}
