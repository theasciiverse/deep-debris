package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Melon extends Cube {
    public Melon() {
        super("melon", "ῦ", 2F, 2F, CubeCategory.TERRAIN, (byte)5, 4, 0, 2, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Loved().setInitialPacking(1).setInitialEndTick(Game.second*30).setSuccessIncrement(Game.second*30)
                )));
        factions.add(1);
        factions.add(41);
    }
}
