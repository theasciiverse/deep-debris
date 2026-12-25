package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.EngineGravityAbility;
import debris.cube.ability.EngineGravityAnimation;
import debris.cube.ability.Wire;

import java.util.ArrayList;
import java.util.List;

public class EngineGravity extends Cube {
    public EngineGravity() {
        super("engine_gravity", "✢", 15F, 15F, CubeCategory.TERRAIN, (byte)-54, 20, 0, 0, 15, 0, 1,
                new ArrayList<>(List.of(
                        new EngineGravityAbility().addComplementReturnThis(new EngineGravityAnimation()),
                        new Wire().setCapacityBeforeTransfer(2).setTransferRate((short)(Game.second/4))
                )));
        factions.add(2);
    }
}
