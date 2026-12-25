package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class EvilEye extends Cube {
    public EvilEye() {
        super("evil_eye", "☉", 3f, 3f, CubeCategory.FEATURE, (byte)9, 7, 0, 0, 2, 3, 1, new ArrayList<>(List.of(
                new Eye().setDamage(1).setTicksUntilDamage((short)(Game.second*5)),
                new Regen().setRegen(6)
        )));
        factions.add(1);
    }
}
