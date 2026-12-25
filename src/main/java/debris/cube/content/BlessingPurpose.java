package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Addon;
import debris.cube.ability.Gathering;

import java.util.ArrayList;
import java.util.List;

public class BlessingPurpose extends Cube {
    public BlessingPurpose() {
        super("edict_purpose", "ě", 2F, 2F, CubeCategory.FEATURE, (byte)-43, 17, 2, 0, 0, 8, 2, new ArrayList<>(List.of(
                new Addon(), new Gathering()
        )));
        factions.add(3);
    }
}
