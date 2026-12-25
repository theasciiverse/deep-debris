package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AlwaysFaction;
import debris.cube.ability.Equilibrium;
import debris.cube.ability.Toymaker;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class ToyFactory extends Cube {
    public ToyFactory() {
        super("toy_factory", "թ", 12f, 12f, CubeCategory.VOLATILE, (byte)3, 26, 4, 10, 5, 0, 3,
                new ArrayList<>(List.of(
                        new Toymaker(),
                        new Equilibrium().setEquilibrium(3).setTicksUntilChargeIteration((short)(Game.second*30)),
                        new Wire().setTransferRate((short)(Game.second*60)).setCapacityBeforeTransfer(20),
                        new AlwaysFaction().setFaction(63)
                )));
        factions.add(3);
        factions.add(63);
    }
}
