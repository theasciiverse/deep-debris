package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Defence;
import debris.cube.ability.Melee;

import java.util.ArrayList;
import java.util.List;

public class Guardian extends Cube {
    public Guardian() {
        super("guardian", "⛨", 12f, 12f, CubeCategory.FEATURE, (byte)10, 19, 16, 1, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Melee().setTicksUntilDamage((short)(Game.second*10)).setDamage(8),
                        new Defence().setArmour(6).setArmourRecoveryDelay(Game.second*3)
                )));
        factions.add(3);
    }
}
