package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Phase;
import debris.cube.ability.Regen;
import debris.cube.ability.Seeking;

import java.util.ArrayList;
import java.util.List;

public class Orb extends Cube {
    public Orb() {
        super("orb", "•", 5f, 5f, CubeCategory.TERRAIN, (byte)1, 5, 0, 0, 5, 0, 0, new ArrayList<>(List.of(
                new Phase(),
                new Seeking(),
                new Regen().setRegen(10)
        )));
        opaque = false;
        factions.add(3);
    }
}
