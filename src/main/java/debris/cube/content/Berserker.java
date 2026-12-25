package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Berserker extends Cube {
    public Berserker() {
        super("berserker", "꘨", 14F, 14F, CubeCategory.FEATURE, (byte)6, 17, 8, 0, 6, 0, 0, new ArrayList<>(List.of(
                new Melee().setDamage(1).setTicksUntilDamage((short)(Game.second*2)),
                new Mobile().setTicksUntilMove((short)(Game.second*4)),
                new Berserk().setStrength(1).setThreshold(3),
                new Regen().setRegen(4),
                new Weight().setHover((short)3)
        )));
        factions.add(1);
    }
}
