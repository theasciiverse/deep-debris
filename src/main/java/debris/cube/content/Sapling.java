package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Branching;
import debris.cube.ability.Regen;

import java.util.ArrayList;
import java.util.List;

public class Sapling extends Cube {
    public Sapling() {
        super("sapling", "⸙", 13F, 13F, CubeCategory.FEATURE, (byte)5, 17, 4, 12, 0, 0, 0, new ArrayList<>(List.of(
                new Branching().setMaxTwigs((byte)5).setTicksUntilBranching((short)(Game.second*12)),
                new Regen().setRegen(5),
                new AlwaysFaction().setFaction(1)
        )));
        factions.add(1);
    }
}
