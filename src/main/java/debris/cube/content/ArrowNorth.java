package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class ArrowNorth extends Cube {
    public ArrowNorth() {
        super("arrow_north", "↥", 1F, 1F, CubeCategory.TOKEN, (byte)5, 0, 1, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Projectile().setDamage(2).setYIncrement(1).addComplementReturnThis(new ArrowAnimation()),
                        new Mortality().setLifespan((short)(Game.second*3))
                )));
    }
}
