package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Asphyxiate;
import debris.cube.ability.Feeding;
import debris.cube.ability.UnlinkedMawTeleport;
import debris.cube.ability.Vacuum;

import java.util.ArrayList;
import java.util.List;

public class Maw extends Cube {
    public Maw() {
        super("maw", "\u2BDA", 7F, 7F, CubeCategory.VOLATILE, (byte)20, 16, 5, 0, 4, 5, 1, new ArrayList<>(List.of(
                new UnlinkedMawTeleport(), new Feeding(), new Vacuum(),
                new Asphyxiate().setTicksUntilDamage((short)100).setDamage((short)2)
        )));
        opaque = false;
        factions.add(1);
    }
}
