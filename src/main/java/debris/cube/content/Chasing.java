package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class Chasing extends Cube {
    public Chasing() {
        super("chasing", "≖", 9F, 9F, CubeCategory.FEATURE, (byte)-6, 6, 3, 0, 2, 1, 0,
                new ArrayList<>(List.of(
                        new Addon(),
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/5))
                )));
        factions.add(2);
    }
}
