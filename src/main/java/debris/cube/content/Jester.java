package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Hypocrisy;
import debris.cube.ability.Melee;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Jester extends Cube {
    public Jester() {
        super("jester", "⚜", 4F, 4F, CubeCategory.FEATURE, (byte)6, 14, 8, 0, 6, 0, 0, new ArrayList<>(List.of(
                new Hypocrisy().setStack(5),
                new Mobile().setTicksUntilMove((short)(Game.second*5)),
                new Weight().setHover((short)0),
                new Melee().setDamage(4).setTicksUntilDamage((short)(Game.second*4))
        )));
        factions.add(1);
    }
}
