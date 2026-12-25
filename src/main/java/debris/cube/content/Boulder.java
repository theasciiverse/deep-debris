package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Crush;
import debris.cube.ability.LongFall;
import debris.cube.ability.Sinking;

import java.util.ArrayList;
import java.util.List;

public class Boulder extends Cube {
    public Boulder() {
        super("boulder", "ⵔ", 8F, 8F, CubeCategory.FEATURE, (byte)25, 5, 3, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Sinking().setHover((short)0),
                new Crush(),
                new LongFall().setFall((short)8)
        )));
        factions.add(1);
    }
}
