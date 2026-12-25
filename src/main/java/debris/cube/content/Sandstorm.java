package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.LongFall;
import debris.cube.ability.Lurking;
import debris.cube.ability.Sandy;

import java.util.ArrayList;
import java.util.List;

public class Sandstorm extends Cube {
    public Sandstorm() {
        super("sandstorm", "؏", 7f, 7f, CubeCategory.VOLATILE, (byte)35, 20, 1, 12, 3, 2, 0,
                new ArrayList<>(List.of(
                        new Sandy().setTicksUntilCreation((short)(Game.second*4)),
                        new Lurking(),
                        new LongFall().setFall((short)8)

                )));
        opaque = false;
        factions.add(2);
    }
}
