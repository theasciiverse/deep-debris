package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Deflect;
import debris.cube.ability.LongFall;

import java.util.ArrayList;
import java.util.List;

public class Umbrella extends Cube {
    public Umbrella() {
        super("umbrella", "☂", 8F, 8F, CubeCategory.FEATURE, (byte)20, 9, 7, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Deflect(), new LongFall().setFall((short)1)
        )));
        factions.add(3);
    }
}
