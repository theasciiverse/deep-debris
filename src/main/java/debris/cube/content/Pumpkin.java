package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Rattle;

import java.util.ArrayList;
import java.util.List;

public class Pumpkin extends Cube {
    public Pumpkin() {
        super("pumpkin", "ѽ", 4F, 4F, CubeCategory.TERRAIN, (byte)55, 4, 2, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Rattle().setWither(3)
        )));
        factions.add(1);
    }
}
