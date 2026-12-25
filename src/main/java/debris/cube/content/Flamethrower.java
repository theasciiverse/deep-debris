package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.ThrowFlame;

import java.util.ArrayList;
import java.util.List;

public class Flamethrower extends Cube {
    public Flamethrower() {
        super("flamethrower", "❈", 6F, 6F, CubeCategory.FEATURE, (byte)5, 15, 6, 6, 1, 1, 0, new ArrayList<>(List.of(
                new ThrowFlame(),
                new AlwaysFaction().setFaction(16)
        )));
        factions.add(2);
        factions.add(16);
    }
}
