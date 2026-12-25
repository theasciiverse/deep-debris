package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Regen;

import java.util.ArrayList;
import java.util.List;

public class Flesh extends Cube {
    public Flesh() {
        super("flesh", "Ж", 6f, 6f, CubeCategory.TERRAIN, (byte)32, 9, 0, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Regen().setRegen(60)
        )));
        factions.add(1);
    }
}
