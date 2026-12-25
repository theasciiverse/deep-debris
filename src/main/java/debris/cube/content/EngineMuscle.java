package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EngineMuscle extends Cube {
    public EngineMuscle() {
        super("engine_muscle", "ﬓ", 2F, 8F, CubeCategory.TERRAIN, (byte)-37, 10, 0, 0, 10, 0, 0,
                new ArrayList<>(List.of(
                        new Training(),
                        new Regen().setRegen(3),
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/8))
                )));
        factions.add(1);
    }
}
