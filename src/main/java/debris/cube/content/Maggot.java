package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Weight;
import debris.cube.ability.MaggotAbility;
import debris.cube.ability.Mobile;

import java.util.ArrayList;
import java.util.List;

public class Maggot extends Cube {
    public Maggot() {
        super("maggot", "ᵔ", 3F, 3F, CubeCategory.FEATURE, (byte)3, 6, 2, 2, 2, 0, 0, new ArrayList<>(List.of(
                new MaggotAbility(), new Mobile().setTicksUntilMove((short)(Game.second/2)),
                new Weight().setHover((short)4)
        )));
        factions.add(1);
    }
}
