package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Facilitate;

import java.util.ArrayList;
import java.util.List;

public class Facilitator extends Cube {
    public Facilitator() {
        super("facilitator", "⏭", 8f, 8f, CubeCategory.VOLATILE, (byte)2, 25, 0, 0, 12, 10, 3,
                new ArrayList<>(List.of(
                        new Facilitate()
                )));
        factions.add(3);
    }
}
