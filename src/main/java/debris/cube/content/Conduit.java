package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class Conduit extends Cube {
    public Conduit() {
        super("conduit", "┼", 2F, 2F, CubeCategory.CRAFTONLY, (byte)96, 2, 1, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/5))
                )));
        opaque = false;
    }
}
