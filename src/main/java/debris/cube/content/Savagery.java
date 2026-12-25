package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.SavageryAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Savagery extends Cube {
    public Savagery() {
        super("savagery", "४", 0F, 0F, CubeCategory.FEATURE, (byte)21, 8, 3, 0, 0, 0, 0, new ArrayList<>(List.of(
                new SavageryAbility(),
                new Spell()
        )));
        this.opaque = false;
    }
}
