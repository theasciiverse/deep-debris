package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Disrupt;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class EMP extends Cube {
    public EMP() {
        super("emp", "⁕", 0F, 0F, CubeCategory.FEATURE, (byte)9, 9, 4, 0, 2, 0, 1, new ArrayList<>(List.of(
                new Spell(),
                new Disrupt()
        )));
        factions.add(2);
        opaque = false;
    }
}
