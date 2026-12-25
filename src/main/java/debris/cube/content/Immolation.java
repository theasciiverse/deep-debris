package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Immolate;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Immolation extends Cube {
    public Immolation() {
        super("immolation", "ᴪ", 0F, 0F, CubeCategory.FEATURE, (byte)19, 12, 4, 1, 3, 0, 0, new ArrayList<>(List.of(
                new Spell(),
                new Immolate()
        )));
        factions.add(16);
    }
}
