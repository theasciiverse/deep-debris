package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EngineFragment extends Cube {
    public EngineFragment() {
        super("engine_fragment", "ↂ", 22F, 22F, CubeCategory.TERRAIN, (byte)-21, 25, 10, 0, 10, 0, 0,
                new ArrayList<>(List.of(
                        new Asphyxiate().setTicksUntilDamage(Game.second).setDamage(1),
                        new Gathering(),
                        new EngineFragmentation(),
                        new Wire().setCapacityBeforeTransfer(2).setTransferRate((short)(Game.second/5))
                )));
        factions.add(2);
        opaque = false;
    }
}
