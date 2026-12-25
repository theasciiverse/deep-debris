package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Bones extends Cube {
    public Bones() {
        super("bones", "₮", 5f, 5f, CubeCategory.FEATURE, (byte)26, 10, 0, 4, 3, 0, 0, new ArrayList<>(List.of(
                new Reanimate(),
                new Regen().setRegen(15),
                new AlwaysFaction().setFaction(2)
        )));
        factions.add(2);
    }
}
