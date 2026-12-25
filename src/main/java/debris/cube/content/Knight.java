package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Knight extends Cube {
    public Knight() {
        super("knight", "Ԭ", 14F, 14F, CubeCategory.FEATURE, (byte)7, 23, 13, 0, 3, 0, 1, new ArrayList<>(List.of(
                new Armour(), new Weight().setHover((short)1), new Melee().setDamage(5).setTicksUntilDamage((short)(Game.second*5)),
                new Mobile().setTicksUntilMove((short)(Game.second*5))
        )));
        factions.add(3);
    }
}
