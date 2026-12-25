package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Boundless;
import debris.cube.ability.Hypertrophy;
import debris.cube.ability.Repair;
import debris.cube.ability.Underground;

import java.util.ArrayList;
import java.util.List;

public class Worm extends Cube {
    public Worm() {
        super("worm", "ⸯ", 7F, 7F, CubeCategory.FEATURE, (byte)14, 10, 8, 0, 2, 0, 0, new ArrayList<>(List.of(
                new Repair(),
                new Boundless().setTicksUntilMove((short)(Game.second*3)),
                new Hypertrophy(),
                new Underground()
        )));
        this.opaque = false;
        factions.add(2);
    }
}
