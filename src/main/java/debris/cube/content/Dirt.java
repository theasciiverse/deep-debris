package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Sustenance;

import java.util.ArrayList;
import java.util.List;

public class Dirt extends Cube {
    public Dirt() {
        super("dirt", "⏚", 5F, 5F, CubeCategory.FEATURE, (byte)15, 14, 13, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Sustenance().setExtraHeal(1)
                )));
        factions.add(2);
    }
}
