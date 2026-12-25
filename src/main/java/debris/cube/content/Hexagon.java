package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;

import java.util.ArrayList;
import java.util.List;

public class Hexagon extends Cube {
    public Hexagon() {
        super("hexagon", "⎔", 5F, 5F, CubeCategory.TERRAIN, (byte)2, 9, 0, 0, 3, 0, 0,
                new ArrayList<>(List.of(
                        new AlwaysFaction().setFaction(3)
                )));
        factions.add(1);
        factions.add(2);
        factions.add(3);
    }
}
