package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.Supersaturation;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class ConduitArmour extends Cube {
    public ConduitArmour() {
        super("conduit_armour", "╋", 7F, 7F, CubeCategory.TERRAIN, (byte)-17, 7, 3, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Wire().setCapacityBeforeTransfer(1).setTransferRate((short)(Game.second/5)),
                        new Armour(),
                        new Supersaturation().setArmour(1).setCapacity((short)1).setChargeLoss((short)1)
                )));
        opaque = false;
    }
}
