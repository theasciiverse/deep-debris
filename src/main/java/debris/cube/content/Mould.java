package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Moulding;
import debris.cube.ability.Weight;
import debris.cube.ability.Melee;

import java.util.ArrayList;
import java.util.List;

public class Mould extends Cube {
    public Mould() {
        super("mould", "\uE81E", 2F, 2F, CubeCategory.VOLATILE, (byte)-31, 4, 1, 2, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Moulding(),
                        new Weight().setHover((short)9),
                        new Melee().setTicksUntilDamage((short)(Game.second*2))
                )));
        factions.add(1);
    }
}
