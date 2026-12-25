package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.DeepDebrisAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class DeepDebris extends Cube {
    public DeepDebris() {
        super("deep_debris", "⅌", 0F, 0F, CubeCategory.VOLATILE, (byte)30, 20, 2, 16, 0, 0, 2, new ArrayList<>(List.of(
                new Spell(),
                new DeepDebrisAbility()
        )));
    }
}
