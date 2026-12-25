package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Cloud extends Cube {
    public Cloud() {
        super("cloud", "☁", 4F, 4F, CubeCategory.TERRAIN, (byte)-1, 5, 0, 0, 4, 0, 0, new ArrayList<>(List.of(
                new Sky(),
                new Lurking().setTicksUntilMove((short)(Game.second*7)),
                new Regen().setRegen(8)
        )));
        opaque = false;
        factions.add(2);
    }
}
