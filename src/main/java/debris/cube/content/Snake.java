package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Snake extends Cube {
    public Snake() {
        super("snake", "S", 4F, 14F, CubeCategory.FEATURE, (byte)6, 14, 5, 0, 6, 0, 0, new ArrayList<>(List.of(
                new Hypertrophy(),
                new Mobile().setTicksUntilMove((short)(Game.second*4)),
                new Weight().setHover((short)4),
                new Melee().setDamage(1).setTicksUntilDamage((short)(Game.second*3)),
                new Toxic().setToxins(2)
        )));
        factions.add(1);
    }
}
