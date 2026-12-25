package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Mouse extends Cube {
    public Mouse() {
        super("mouse", "⍞", 5F, 6F, CubeCategory.FEATURE, (byte)19, 8, 3, 0, 4, 0, 1, new ArrayList<>(List.of(
                new Asphyxiate().setDamage(1).setTicksUntilDamage((short)(Game.second*6)),
                new Delve(),
                new Boundless().setTicksUntilMove((short)(Game.second*3)),
                new Underground()
        )));
        factions.add(1);
    }
}
