package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Space extends Cube {
    public Space() {
        super("space", "¨", 1F, 1F, CubeCategory.TERRAIN, (byte)-2, 3, 0, 0, 0, 0, 1,
                new ArrayList<>(List.of(
                    new Backup(),
                    new Curse().setCurse(6)
        )));
        factions.add(2);
        opaque = false;
    }
}
