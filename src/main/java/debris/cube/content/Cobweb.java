package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Conceal;
import debris.cube.ability.Trapping;

import java.util.ArrayList;
import java.util.List;

public class Cobweb extends Cube {
    public Cobweb() {
        super("cobweb", "⍟", 7f, 7f, CubeCategory.TERRAIN, (byte)37, 8, 7, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Trapping().setStrength(80),
                        new Conceal()
                )));
        opaque = false;
        factions.add(1);
    }
}
