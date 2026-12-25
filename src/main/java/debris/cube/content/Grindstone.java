package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Sharpen;

import java.util.ArrayList;
import java.util.List;

public class Grindstone extends Cube {
    public Grindstone() {
        super("grindstone", "≘", 11F, 11F, CubeCategory.CRAFTONLY, (byte)17, 15, 14, 0, 0, 0, 1, new ArrayList<>(List.of(
                new Sharpen()
        )));
        this.opaque = false;
        factions.add(2);
        factions.add(3);
    }
}
