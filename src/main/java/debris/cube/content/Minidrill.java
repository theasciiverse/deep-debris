package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Bore;
import debris.cube.ability.Mortality;
import debris.cube.ability.Sinking;

import java.util.ArrayList;
import java.util.List;

public class Minidrill extends Cube {
    public Minidrill() {
        super("minidrill", "⩔", 6F, 6F, CubeCategory.FEATURE, (byte)0, 6, 3, 0, 3, 0, 0,
                new ArrayList<>(List.of(
                        new Bore().setDamage(3).setTicksUntilDamage((short)(Game.second*2.5)),
                        new Sinking().setHover((short)0),
                        new Mortality().setLifespan((short)(Game.second*25))
                )));
    }
}
