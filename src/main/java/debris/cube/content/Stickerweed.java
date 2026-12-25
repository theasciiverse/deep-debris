package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Stickerweed extends Cube {
    public Stickerweed() {
        super("stickerweed", "ΐ", 6F, 6F, CubeCategory.FEATURE, (byte)11, 11, 4, 5, 0, 0, 0, new ArrayList<>(List.of(
                new StickerweedAbility(), new Thorns().setThorns(1), new Burrow()
        )));
        factions.add(1);
    }
}
