package debris.cube.content;

import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.SensePlayerGate;
import debris.cube.ability.SensePlayerGateAnimation;

import java.util.ArrayList;
import java.util.List;

public class PlayerDetector extends Cube {
    public PlayerDetector() {
        super("detector_player", "Զ", 8F, 8F, CubeCategory.TERRAIN, (byte)-44, 19, 4, 0, 6, 5, 0,
                new ArrayList<>(List.of(
                        new SensePlayerGate().addComplementReturnThis(new SensePlayerGateAnimation())
                )));
        opaque = false;
        factions.add(0);
    }
}
