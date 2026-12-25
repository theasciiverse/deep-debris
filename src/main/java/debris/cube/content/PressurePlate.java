package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.SensePressureGate;

import java.util.ArrayList;
import java.util.List;

public class PressurePlate extends Cube {
    public PressurePlate() {
        super("pressure_plate", "_", 6F, 6F, CubeCategory.CRAFTONLY, (byte)50, 22, 10, 0, 8, 0, 0,
                new ArrayList<>(List.of(
                        new SensePressureGate().setTransferAmount((short)2).setCapacity((short)5),
                        new Armour().setArmour(3)
                )));
        opaque = false;
    }
}
