package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Centipede extends Cube {
    public Centipede() {
        super("centipede", "¥", 9F, 9F, CubeCategory.FEATURE, (byte)15, 8, 3, 0, 4, 0, 0,
                new ArrayList<>(List.of(
                        new Melee().setDamage(2).setTicksUntilDamage((short)(Game.second*2)),
                        new Mobile().setTicksUntilMove((short)(Game.second*2)),
                        new Mobile().setTicksUntilMove((short)(Game.second*2)),
                        new Weight().setHover((short)2)
                )));
        factions.add(1);
    }
}
