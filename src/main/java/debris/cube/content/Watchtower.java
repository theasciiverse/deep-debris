package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Archery;

import java.util.ArrayList;
import java.util.List;

public class Watchtower extends Cube {
    public Watchtower() {
        super("watchtower", "ℼ", 13F, 13F, CubeCategory.FEATURE, (byte)5, 15, 3, 5, 4, 1, 0, new ArrayList<>(List.of(
                new Archery(),
                new AlwaysFaction().setFaction(55)
        )));
        opaque = false;
        factions.add(2);
    }
}
