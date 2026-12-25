package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Soul extends Cube {
    public Soul() {
        super("soul", "ƺ", 8F, 8F, CubeCategory.VOLATILE, (byte)8, 13, 0, 0, 1, 8, 4,
                new ArrayList<>(List.of(
                        new Possession(),
                        new Lurking().setTicksUntilMove((short)(Game.second*5))
                )));
        opaque = false;
        factions.add(1);
    }
}
