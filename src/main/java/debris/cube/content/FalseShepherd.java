package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.Lurking;
import debris.cube.ability.RandomTeleport;
import debris.cube.ability.Vacuum;

import java.util.ArrayList;
import java.util.List;

public class FalseShepherd extends Cube {
    public FalseShepherd() {
        super("false_shepherd", "ꘐ", 6F, 6F, CubeCategory.VOLATILE, (byte)-7, 25, 8, 0, 6, 10, 1,
                new ArrayList<>(List.of(
                        new RandomTeleport(), new Armour().setArmour(2), new Lurking().setTicksUntilMove((short)200),
                        new Vacuum()
                )));
        opaque = false;
        factions.add(2);
    }
}
