package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Bubble extends Cube {
    public Bubble() {
        super("bubble", "⬤", 8F, 8F, CubeCategory.TERRAIN, (byte)11, 9, 7, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Conceal(),
                new Supersaturation().setArmour(1).setChargeLoss((short)1).setCapacity((short)2),
                new Weight().setHover((short)1),
                new LongFall().setFall((short)1)
        )));
        factions.add(1);
        opaque = false;
    }
}
