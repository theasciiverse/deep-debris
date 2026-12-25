package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Harvest extends Cube {
    public Harvest() {
        super("harvest", "$", 0F, 0F, CubeCategory.FEATURE, (byte)4, 2, 1, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Spell(),
                        new Harvesting(),
                        new Touch().setDamage(0)
        )));
        factions.add(0);
    }
}
