package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Pedestal;
import debris.cube.ability.Rebound;

import java.util.ArrayList;
import java.util.List;

public class ForceProjector extends Cube {
    public ForceProjector() {
        super("force_projector", "ğ", 6F, 6F, CubeCategory.FEATURE, (byte)22, 11, 5, 0, 6, 0, 0,
                new ArrayList<>(List.of(
                        new Rebound(),
                        new Pedestal()
                )));
        factions.add(3);
    }
}
