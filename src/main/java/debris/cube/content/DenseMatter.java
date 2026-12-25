package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Armour;
import debris.cube.ability.DenseMatterAnimation;
import debris.cube.ability.Sinking;
import debris.cube.ability.Supersaturation;

import java.util.ArrayList;
import java.util.List;

public class DenseMatter extends Cube {
    public DenseMatter() {
        super("dense_matter", "◎", 2F, 2F, CubeCategory.TERRAIN, (byte)21, 6, 2, 0, 1, 0, 0,
                new ArrayList<>(List.of(
                        new Armour(),
                        new Supersaturation().addComplementReturnThis(new DenseMatterAnimation()),
                        new Sinking().setHover((short)0)
        )));
        factions.add(2);
    }
}
