package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.AirVent;
import debris.cube.ability.Floating;
import debris.cube.ability.Weight;

import java.util.ArrayList;
import java.util.List;

public class Vent extends Cube {
    public Vent() {
        super("air_vent", "▤", 5F, 5F, CubeCategory.VOLATILE, (byte)15, 18, 8, 4, 4, 0, 0, new ArrayList<>(List.of(
                new AirVent(), new Floating().setFloat((short)1), new Weight().setHover((short)1)
        )));
        factions.add(3);
        factions.add(41);
        opaque = false;
    }
}
