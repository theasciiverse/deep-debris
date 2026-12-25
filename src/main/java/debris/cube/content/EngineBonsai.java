package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EngineBonsai extends Cube {
    public EngineBonsai() {
        super("engine_bonsai", "♧", 11F, 11F, CubeCategory.TERRAIN, (byte)-20, 12, 0, 0, 9, 0, 0,
                new ArrayList<>(List.of(
                        new EngineSolar(),
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/5)),
                        new Regen().setRegen(15)
                )));
        factions.add(1);
    }
}
