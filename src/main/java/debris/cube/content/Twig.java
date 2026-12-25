package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Twig extends Cube {
    public Twig() {
        super("twig", "ᚴ", 1F, 1F, CubeCategory.TOKEN, (byte)70, 1, 1, 1, 1, 0, 0, new ArrayList<>(List.of(
                new Snag().addComplementReturnThis(new TwigSnap()),
                new Thorns().setThorns(1),
                new Compressed()
        )));
        opaque = false;
        factions.add(1);
    }
}
