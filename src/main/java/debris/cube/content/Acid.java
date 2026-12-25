package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Asphyxiate;
import debris.cube.ability.Bore;
import debris.cube.ability.Liquid;

import java.util.ArrayList;
import java.util.List;

public class Acid extends Cube {
    public Acid() {
        super("acid", "≋", 2F, 2F, CubeCategory.FEATURE, (byte)90, 6, 3, 0, 3, 0, 0, new ArrayList<>(List.of(
                new Liquid(), new Bore().setDamage(1).setTicksUntilDamage(Game.second),
                new Asphyxiate().setTicksUntilDamage((short)(Game.second/2))
        )));
        opaque = false;
        factions.add(2);
        factions.add(41);
    }
}
