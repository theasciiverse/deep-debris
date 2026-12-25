package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.SoochAbility;

import java.util.ArrayList;
import java.util.List;

public class Sooch extends Cube {
    public Sooch() {
        super("sooch", "ʚ", 4F, 4F, CubeCategory.VOLATILE, (byte)15, 8, 0, 4, 2, 0, 2, new ArrayList<>(List.of(
                new SoochAbility())));
    }
}
