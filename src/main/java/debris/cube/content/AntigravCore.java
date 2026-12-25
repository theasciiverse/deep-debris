package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Antigrav;

import java.util.ArrayList;
import java.util.List;

public class AntigravCore extends Cube {
    public AntigravCore() {
        super("antigrav_core", "ᵿ", 8f, 8f, CubeCategory.VOLATILE, (byte)5, 20, 0, 0, 10, 10, 0,
                new ArrayList<>(List.of(
                        new Antigrav()
                )));
        factions.add(3);
    }
}
