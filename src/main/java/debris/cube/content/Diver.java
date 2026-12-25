package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Diver extends Cube {
    public Diver() {
        super("diver", "⧁", 5F, 5F, CubeCategory.FEATURE, (byte)15, 12, 6, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                        new Delve(),
                        new Melee().setDamage(3).setTicksUntilDamage((short)(Game.second*4)),
                        new Mobile().setTicksUntilMove((short)(Game.second*2)),
                        new Sinking().setHover((short)0)
                )));
        opaque = false;
        factions.add(1);
        factions.add(3);
        factions.add(41);
    }
}
