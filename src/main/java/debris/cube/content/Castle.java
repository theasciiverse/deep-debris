package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Castle extends Cube {
    public Castle() {
        super("castle", "⛫", 28f, 28f, CubeCategory.VOLATILE, (byte)-12, 35, 2, 23, 5, 0, 5,
                new ArrayList<>(List.of(
                        new Knighting(),
                        new Wire().setTransferRate((short)(Game.second*120)).setCapacityBeforeTransfer(3),
                        new Equilibrium().setEquilibrium(3).setTicksUntilChargeIteration((short)(Game.second*40)),
                        new AlwaysFaction().setFaction(3)
                )));
        factions.add(3);
    }
}
