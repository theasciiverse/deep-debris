package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Displace;
import debris.cube.ability.Spell;

import java.util.ArrayList;
import java.util.List;

public class Hold extends Cube {
    public Hold() {
        super("hold", "⤊", 0F, 0F, CubeCategory.FEATURE, (byte)9, 4, 2, 0, 0, 0, 0,
                new ArrayList<>(List.of(
                        new Spell(),
                        new Displace()
                )));
        this.opaque = false;
    }
}
