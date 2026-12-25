package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Fuddle;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Befuddle extends Cube {
    public Befuddle() {
        super("befuddle", "⅋", 0F, 0F, CubeCategory.FEATURE, (byte)14, 5, 1, 0, 3, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new Fuddle()
        )));
    }
}
