package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Fading;
import debris.cube.ability.Mortality;

import java.util.ArrayList;
import java.util.List;

public class PlagueIcon extends Cube {
    public PlagueIcon() {
        super("plague_icon", "☠", 1F, 1F, CubeCategory.TOKEN, Byte.MIN_VALUE, 0, 0, 0, 0, 0, 1,
                new ArrayList<>(List.of(
                        new Mortality().setLifespan((short)(Game.second/3)),
                        new Fading()
                )));
        opaque = false;
    }
}
