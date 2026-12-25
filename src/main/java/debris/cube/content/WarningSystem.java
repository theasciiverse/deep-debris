package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Warn;

import java.util.ArrayList;
import java.util.List;

public class WarningSystem extends Cube {
    public WarningSystem() {
        super("warning_system", "ᴉ", 15F, 15F, CubeCategory.FEATURE, (byte)-16, 6, 0, 0, 2, 3, 1,
                new ArrayList<>(List.of(
                        new Warn()
                )));
        factions.add(3);
    }
}
