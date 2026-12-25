package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Liquid;
import debris.cube.ability.Pressure;

import java.util.ArrayList;
import java.util.List;

public class Air extends Cube {
    public Air() {
        super("air", "ᖗ", 1F, 1F, CubeCategory.TOKEN, (byte)65, 3, 2, 0, 1, 0, 0, new ArrayList<>(List.of(
                new Liquid(), new Pressure().setTicksUntilDamage((short)(Game.second*5))
        )));
        opaque = false;
        factions.add(2);
        factions.add(41);
    }
}
