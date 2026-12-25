package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.CondenseAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Condense extends Cube {
    public Condense() {
        super("condense", "⤓", 0F, 0F, CubeCategory.FEATURE, (byte)13, 6, 3, 0, 0, 0, 0, new ArrayList<>(List.of(
                new CondenseAbility(),
                new Spell()
        )));
        this.opaque = false;
    }
}
