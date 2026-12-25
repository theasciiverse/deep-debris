package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Blubber extends Cube {
    public Blubber() {
        super("blubber", "ß", 44F, 63F, CubeCategory.FEATURE, (byte)9, 23, 7, 0, 2, 0, 0,
                new ArrayList<>(List.of(
                    new Weight().setHover((short)1),
                    new Melee().setDamage(1).setTicksUntilDamage((short)(Game.second*3)),
                    new Mobile().setTicksUntilMove((short)(Game.second*6))
        )));
        factions.add(1);
    }
}
