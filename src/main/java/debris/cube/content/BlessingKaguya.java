package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.Rebirth;

import java.util.ArrayList;
import java.util.List;

public class BlessingKaguya extends Cube {
    public BlessingKaguya() {
        super("blessing_kaguya", "⯟", 9F, 9F, CubeCategory.FEATURE, (byte)-18, 15, 6, 9, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Addon(), new Rebirth()
                )));
        factions.add(2);
    }
}
