package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Compressed;
import debris.cube.ability.Infertile;

import java.util.ArrayList;
import java.util.List;

public class Cobblestone extends Cube {
    public Cobblestone() {
        super("cobblestone", "⌘", 4f, 4f, CubeCategory.TERRAIN, (byte)70, 4, 0, 2, 0, 0, 0, new ArrayList<>(List.of(
                new Compressed().setPacking(3), new Infertile().setDamage(1.5)
        )));
        factions.add(3);
    }
}
