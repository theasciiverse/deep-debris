package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Ascending;
import debris.cube.ability.Asphyxiate;
import debris.cube.ability.Sinking;

import java.util.ArrayList;
import java.util.List;

public class Gravel extends Cube {
    public Gravel() {
        super("gravel", "※", 3F, 3F, CubeCategory.TERRAIN, (byte)15, 2, 1, 0, 1, 0, 0, new ArrayList<>(List.of(
                new Asphyxiate(),
                new Sinking().setHover((short)0),
                new Ascending().setFloatRate(200).setFloat((short)0)
        )));
        opaque = false;
        factions.add(2);
    }
}
