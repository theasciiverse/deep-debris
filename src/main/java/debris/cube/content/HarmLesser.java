package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Spell;
import debris.cube.ability.Touch;
import debris.cube.ability.Pierce;

import java.util.ArrayList;
import java.util.List;

public class HarmLesser extends Cube {
    public HarmLesser() {
        super("harm_lesser", "¸", 0F, 0F, CubeCategory.FEATURE, (byte)33, 0, 1, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new Touch(),
                new Pierce()
        )));
    }
}
