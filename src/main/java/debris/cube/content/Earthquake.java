package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Quake;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Earthquake extends Cube {
    public Earthquake() {
        super("earthquake", "⩬", 0F, 0F, CubeCategory.FEATURE, (byte)12, 8, 2, 0, 3, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new Quake()
        )));
    }
}
