package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;
import debris.cube.ability.Seeking;

import java.util.ArrayList;
import java.util.List;

public class Wraith extends Cube {
    public Wraith() {
        super("wraith", "ᛤ", 15f, 15f, CubeCategory.VOLATILE, (byte)-27, 37, 15, 4, 4, 10, 4, new ArrayList<>(List.of(
                new Seeking(),
                new Melee().setDamage(2).setTicksUntilDamage(Game.second),
                new Weight().setHover((short)30)
        )));
        factions.add(2);
    }
}
