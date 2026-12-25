package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Radioactive;

import java.util.ArrayList;
import java.util.List;

public class Supernova extends Cube {
    public Supernova() {
        super("supernova", "᛭", 2f, 2f, CubeCategory.VOLATILE, (byte)-26, 65, 40, 15, 10, 0, 0,
                new ArrayList<>(List.of(
                        new AlwaysFaction().setFaction(16),
                        new Radioactive().setDamage(1000).setTicksUntilDamage((short)(Game.second*4))
                )));
        factions.add(2);
        factions.add(16);
    }
}
