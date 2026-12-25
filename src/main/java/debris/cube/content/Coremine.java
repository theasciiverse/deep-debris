package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Bore;
import debris.cube.ability.CoremineAbility;
import debris.cube.ability.Sinking;

import java.util.ArrayList;
import java.util.List;

public class Coremine extends Cube {
    public Coremine() {
        super("coremine", "⍾", 25F, 25F, CubeCategory.VOLATILE, (byte)-8, 35, 15, 10, 8, 0, 2,
                new ArrayList<>(List.of(
                        new Bore().setDamage(10).setTicksUntilDamage((short)(Game.second*5)),
                        new CoremineAbility(),
                        new Sinking().setHover((short)0)
                )));
    }
}
