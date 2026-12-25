package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.CoreTetherAbility;
import debris.cube.ability.Weight;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class TetherCore extends Cube {
    public TetherCore() {
        super("tether_core", "⮗", 40f, 40f, CubeCategory.TOKEN, Byte.MIN_VALUE, new int[6],
                new ArrayList<>(List.of(
                        new CoreTetherAbility(),
                        new Thorns(),
                        new Weight().setHover((short)1)
                )));
        factions.add(0);
    }
}
