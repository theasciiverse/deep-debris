package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Radioactive;

import java.util.ArrayList;
import java.util.List;

public class Uranium extends Cube {
    public Uranium() {
        super("uranium", "☢", 18f, 18f, CubeCategory.FEATURE, (byte)-8, 10, 0, 3, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Radioactive().setTicksUntilDamage((short)(Game.second*10)).setDamage(0.25),
                        new AlwaysFaction().setFaction(2)
                )));
        factions.add(2);
    }
}
