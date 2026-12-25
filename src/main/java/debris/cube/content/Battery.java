package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Equilibrium;
import debris.cube.ability.Precharged;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class Battery extends Cube {
    public Battery() {
        super("battery", "⫩", 5F, 5F, CubeCategory.TERRAIN, (byte)-16, 6, 3, 0, 3, 0, 0,
                new ArrayList<>(List.of(
                        new Precharged().setInitialCharge(10),
                        new Equilibrium().setTicksUntilChargeIteration((short)(Game.second*150)).setEquilibrium(5),
                        new Wire().setCapacityBeforeTransfer(0).setTransferRate((short)(Game.second/3))
                )));
        factions.add(2);
    }
}
