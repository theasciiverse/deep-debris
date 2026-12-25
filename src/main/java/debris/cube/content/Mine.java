package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Mine extends Cube {
    public Mine() {
        super("mine", "⊡", 4F, 4F, CubeCategory.FEATURE, (byte)9, 9, 4, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Burrow(),
                new MineAbility().setDamage(5)
        )));
        factions.add(3);
        opaque = false;
    }
}
