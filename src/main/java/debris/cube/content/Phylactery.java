package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.PhylacteryAbility;

import java.util.ArrayList;
import java.util.List;

public class Phylactery extends Cube {
    public Phylactery() {
        super("phylactery", "꘏", 33F, 33F, CubeCategory.CRAFTONLY, (byte)-98, 200, 44, 66, 0, 33, 55,
                new ArrayList<>(List.of(
                        new PhylacteryAbility()
                )));
        this.opaque = false;
    }
}
