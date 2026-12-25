package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.ExtraLife;

import java.util.ArrayList;
import java.util.List;

public class BlessingWill extends Cube {
    public BlessingWill() {
        super("blessing_will", "⁜", 5F, 5F, CubeCategory.FEATURE, (byte)30, 15, 6, 9, 0, 0, 0, new ArrayList<>(List.of(
                new Addon(), new ExtraLife()
        )));
        factions.add(1);
    }
}
