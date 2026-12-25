package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Dilution;
import debris.cube.ability.Neurotoxin;

import java.util.ArrayList;
import java.util.List;

public class Asbestos extends Cube {
    public Asbestos() {
        super("asbestos", "ӿ", 11F, 11F, CubeCategory.TERRAIN, (byte)5, 12, 5, 4, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Dilution(),
                        new Neurotoxin().setAtrophy((short)2)
                )));
    }
}
