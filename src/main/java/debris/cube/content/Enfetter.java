package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Fetter;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Enfetter extends Cube {
    public Enfetter() {
        super("enfetter", "↡", 0F, 0F, CubeCategory.FEATURE, (byte)10, 7, 2, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new Fetter()
        )));
    }
}
