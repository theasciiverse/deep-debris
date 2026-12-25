package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Blessing;
import debris.cube.ability.Retribution;

import java.util.ArrayList;
import java.util.List;

public class NamelessAltar extends Cube {
    public NamelessAltar() {
        super("nameless_altar", "ᙉ", 2F, 2F, CubeCategory.FEATURE, (byte)-15, 12, 0, 0, 5, 2, 5,
                new ArrayList<>(List.of(
                        new Blessing(),
                        new Retribution().setCurse(5)
                )));
        factions.add(3);
    }
}
