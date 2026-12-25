package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class DeepBreath extends Cube {
    public DeepBreath() {
        super("deep_breath", "θ", 4F, 4F, CubeCategory.FEATURE, (byte)-1, 14, 8, 0, 6, 0, 0,
                new ArrayList<>(List.of(
                        new CoreLink(),
                        new Liquid(),
                        new Pressure().setTicksUntilDamage(Game.second),
                        new Engulf()
                )));
        opaque = false;
        factions.add(2);
        factions.add(41);
    }
}
