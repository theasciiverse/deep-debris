package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Skeleton extends Cube {
    public Skeleton() {
        super("skeleton", "ⵅ", 4f, 4f, CubeCategory.TOKEN, (byte)26, 0, 0, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Undead(),
                new Melee().setTicksUntilDamage((short)(Game.second*4)).setDamage(3),
                new Mobile().setTicksUntilMove((short)(Game.second*8)),
                new Weight().setHover((short)1)
        )));
        factions.add(2);
    }
}
