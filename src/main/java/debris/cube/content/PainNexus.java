package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.PainNexusAbility;

import java.util.ArrayList;
import java.util.List;

public class PainNexus extends Cube {
    public PainNexus() {
        super("pain_nexus", "⚵", 16f, 16f, CubeCategory.VOLATILE, (byte)1, 20, 0, 0, 0, 5, 1,
                new ArrayList<>(List.of(
                        new PainNexusAbility()
                )));
        factions.add(3);
    }
}
