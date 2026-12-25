package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Field;
import debris.cube.ability.Lurking;

import java.util.ArrayList;
import java.util.List;

public class Lily extends Cube {
    public Lily() {
        super("lily", "⁘", 2F, 2F, CubeCategory.VOLATILE, (byte)-1, 3, 0, 2, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Field().setTicksUntilFielding((short)(Game.second*4)),
                        new Lurking().setTicksUntilMove((short)(Game.second*40))
                )));
        factions.add(1);
    }
}
