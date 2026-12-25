package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Horse extends Cube {
    public Horse() {
        super("horse", "♘", 17F, 17F, CubeCategory.FEATURE, (byte)4, 28, 18, 0, 8, 0, 2,
                new ArrayList<>(List.of(
                        new Mount(),
                        new Armour().setArmour(2),
                        new Weight().setHover((short)3),
                        new Mobile().setTicksUntilMove((short)(Game.second*2))
        )));
        opaque = false;
        factions.add(1);
    }
}
