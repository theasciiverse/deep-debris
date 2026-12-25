package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.ForceGate;

import java.util.ArrayList;
import java.util.List;

public class Forcefield extends Cube {
    public Forcefield() {
        super("forcefield", "ᚙ", 20F, 20F, CubeCategory.FEATURE, (byte)5, 15, 10, 0, 5, 0, 0, new ArrayList<>(List.of(
                new ForceGate()
        )));
        opaque = false;
    }
}
