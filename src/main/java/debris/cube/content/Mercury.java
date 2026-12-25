package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Liquid;
import debris.cube.ability.Neurotoxin;

import java.util.ArrayList;
import java.util.List;

public class Mercury extends Cube {
    public Mercury() {
        super("mercury", "☿", 2F, 2F, CubeCategory.TERRAIN, (byte)20, 6, 3, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Liquid(),
                new Neurotoxin().setAtrophy((short)3)
        )));
        opaque = false;
        factions.add(1);
        factions.add(41);
    }
}
