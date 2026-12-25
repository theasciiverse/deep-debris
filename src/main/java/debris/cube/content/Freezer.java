package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Chill;

import java.util.ArrayList;
import java.util.List;

public class Freezer extends Cube {
    public Freezer() {
        super("freezer", "⧆", 6F, 6F, CubeCategory.FEATURE, (byte)4, 13, 6, 2, 3, 0, 0,
                new ArrayList<>(List.of(
                        new Chill(),
                        new AlwaysFaction().setFaction(41)
                )));
        factions.add(2);
        factions.add(41);
    }
}
