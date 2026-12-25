package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Kamikaze;
import debris.cube.ability.Wirable;

import java.util.ArrayList;
import java.util.List;

public class BrokenToy extends Cube {
    public BrokenToy() {
        super("toy_broken", "꘣", 2f, 3f, CubeCategory.FEATURE, (byte)20, 6, 3, 0, 4, 0, 0,
                new ArrayList<>(List.of(
                        new Kamikaze().setTicksUntilMove((short)(Game.second*2)),
                        new Weight().setHover((short)0),
                        new Wirable()
                )));
        factions.add(2);
    }
}
