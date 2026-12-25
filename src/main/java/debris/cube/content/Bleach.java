package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.BleachAbility;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Bleach extends Cube {
    public Bleach() {
        super("bleach", "⥮", 0F, 0F, CubeCategory.CRAFTONLY, (byte)67, 1, 8, 0, 0, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new BleachAbility()
        )));
    }
}
