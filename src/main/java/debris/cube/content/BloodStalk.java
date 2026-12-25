package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Floating;
import debris.cube.ability.Growing;
import debris.cube.ability.Leach;
import debris.cube.ability.Thorns;

import java.util.ArrayList;
import java.util.List;

public class BloodStalk extends Cube {
    public BloodStalk() {
        super("blood_stalk", "☦", 6F, 12F, CubeCategory.TERRAIN, (byte)6, 11, 6, 5, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Growing().setHealthThreshold(10).setGrowDamage(5),
                        new Leach().setLeach(4),
                        new Thorns().setThorns(5),
                        new Floating().setFloat((short)0)
                )));
        factions.add(1);
    }
}
