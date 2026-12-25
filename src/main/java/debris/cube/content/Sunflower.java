package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.SunflowerAnimation;
import debris.cube.ability.Maturation;

import java.util.ArrayList;
import java.util.List;

public class Sunflower extends Cube {
    public Sunflower() {
        super("sunflower", "„", 1F, 1F, CubeCategory.TERRAIN, (byte)4, 3, 1, 1, 1, 0, 1, new ArrayList<>(List.of(
                new Maturation().addComplementReturnThis(new SunflowerAnimation())
        )));
        factions.add(1);
        factions.add(16);
    }
}
