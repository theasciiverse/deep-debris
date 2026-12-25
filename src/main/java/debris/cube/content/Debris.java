package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.DebrisAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Debris extends Cube {
    public Debris() {
        super("debris", "؊", 0F, 0F, CubeCategory.FEATURE, (byte)100, 10, 2, 8, 0, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new DebrisAbility()
        )));
        factions.add(2);
    }
}
