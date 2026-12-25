package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Regen;
import debris.cube.ability.Withering;

import java.util.ArrayList;
import java.util.List;

public class Kidneystone extends Cube {
    public Kidneystone() {
        super("kidneystone", "ᙈ", 11f, 11f, CubeCategory.TERRAIN, (byte)45, 4, 0, 0, 1, 0, 0, new ArrayList<>(List.of(
                new Withering().setWither(5), new Regen().setRegen(1)
        )));
        factions.add(1);
    }
}
