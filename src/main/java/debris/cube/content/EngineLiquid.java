package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EngineLiquid extends Cube {
    public EngineLiquid() {
        super("engine_liquid", "ᚔ", 15F, 15F, CubeCategory.TERRAIN, (byte)-43, 18, 0, 0, 18, 0, 0,
                new ArrayList<>(List.of(
                        new EngineHydroelectric().addComplementReturnThis(new EngineHydroelectricAnimation()),
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/5)),
                        new AlwaysFaction().setFaction(41)
                )));
        factions.add(3);
        factions.add(41);
    }
}
