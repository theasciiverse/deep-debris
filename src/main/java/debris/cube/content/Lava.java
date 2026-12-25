package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Lava extends Cube {
    public Lava() {
        super("lava", "≜", 6F, 6F, CubeCategory.FEATURE, (byte)-4, 7, 4, 0, 3, 0, 0,
                new ArrayList<>(List.of(
                        new Cooling().setTimer((short)(Game.second*30)),
                        new Liquid().setTicksUntilMove((short)(Game.second*2.5)),
                        new Bore().setDamage(0).setTicksUntilDamage(Game.second),
                        new Melee().setDamage(1).setTicksUntilDamage(Game.second),
                        new CoreLink().setBaseDepth((short)1),
                        new AlwaysFaction().setFaction(16)
                )));
        opaque = false;
        factions.add(2);
        factions.add(16);
        factions.add(41);
    }
}
