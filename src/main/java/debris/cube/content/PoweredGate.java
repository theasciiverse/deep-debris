package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class PoweredGate extends Cube {
    public PoweredGate() {
        super("powered_gate", "ᕬ", 30F, 30F, CubeCategory.CRAFTONLY, (byte)60, 45, 2, 0, 10, 0, 0,
                new ArrayList<>(List.of(
                        new Gate().setPowerLossTicks((short)(Game.second*2)).addComplementReturnThis(new PoweredGateAnimation()),
                        new Armour().setArmour(1),
                        new Wire().setCapacityBeforeTransfer(5).setTransferRate((short)(Game.second*10))
                )));
    }
}
