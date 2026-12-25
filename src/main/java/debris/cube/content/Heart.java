package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;
import it.unimi.dsi.fastutil.ints.IntArrayList;

import java.util.ArrayList;
import java.util.List;

public class Heart extends Cube {
    public Heart() {
        super("heart", "❤", 1F, 1F, CubeCategory.TERRAIN, (byte)0, 1, 0, 2, 1, 0, 0,
                new ArrayList<>(List.of(
                        new AlwaysFaction().setFaction(41),
                        new ForceGate().setDamage(0),
                        new SolidWater().addComplementReturnThis(new HeartAnimation())
                )));
        opaque = false;
        factions.addAll(new IntArrayList(new int[]{0, 1, 3, 41}));
    }
}
