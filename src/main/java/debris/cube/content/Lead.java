package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Sinking;
import debris.cube.ability.Thick;

import java.util.ArrayList;
import java.util.List;

public class Lead extends Cube {
    public Lead() {
        super("lead", "Ū", 16F, 16F, CubeCategory.TERRAIN, (byte)22, 13, 8, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Thick(),
                        new Sinking().setHover((short)0)
                )));
    }
}
