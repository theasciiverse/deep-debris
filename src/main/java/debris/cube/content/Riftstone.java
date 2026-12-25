package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.ForceGate;
import debris.cube.ability.Foreign;

import java.util.ArrayList;
import java.util.List;

public class Riftstone extends Cube {
    public Riftstone() {
        super("riftstone", "ᛥ", 9F, 9F, CubeCategory.TERRAIN, (byte)-12, 6, 3, 0, 1, 0, 0, new ArrayList<>(List.of(
                new Foreign(), new ForceGate().setDamage(0))));
        opaque = false;
        factions.add(2);
    }
}
