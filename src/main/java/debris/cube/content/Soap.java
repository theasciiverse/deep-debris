package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.SoapAbility;

import java.util.ArrayList;
import java.util.List;

public class Soap extends Cube {
    public Soap() {
        super("soap", "д", 5F, 5F, CubeCategory.FEATURE, (byte)3, 14, 10, 0, 0, 0, 2, new ArrayList<>(List.of(
                new SoapAbility().setMaxStack(2)
        )));
        this.opaque = false;
        factions.add(41);
    }
}
