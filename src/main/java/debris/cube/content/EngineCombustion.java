package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EngineCombustion extends Cube {
    public EngineCombustion() {
        super("engine_combustion", "❂", 17F, 17F, CubeCategory.TERRAIN, (byte)-40, 24, 4, 0, 10, 0, 0,
                new ArrayList<>(List.of(
                        new Combustion(),
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/10))
                )));
        factions.add(2);
        factions.add(16);
    }
}
