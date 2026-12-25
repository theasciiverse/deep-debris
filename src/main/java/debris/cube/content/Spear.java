package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Spear extends Cube {
    public Spear() {
        super("spear", "⍆", 6F, 6F, CubeCategory.FEATURE, (byte)9, 9, 2, 0, 2, 2, 0, new ArrayList<>(List.of(
                new Weight().setHover((short)0),
                new Range().setDamage(4).setTicksUntilDamage((short)(Game.second*4)).setRange(2)
        )));
        opaque = false;
        factions.add(3);
    }
}
