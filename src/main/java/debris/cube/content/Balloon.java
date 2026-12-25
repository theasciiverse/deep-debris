package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ascending;

import java.util.ArrayList;
import java.util.List;

public class Balloon extends Cube {
    public Balloon() {
        super("balloon", "९", 1F, 1F, CubeCategory.TERRAIN, (byte)25, 1, 0, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Ascending().setFloat((short)3)
        )));
        factions.add(3);
    }
}
