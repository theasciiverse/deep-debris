package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.Roll;

public class Sand extends Cube {
    public Sand() {
        super("sand", "Λ", 1F, 1F, CubeCategory.TOKEN, (byte)80, 1, 0, 0, 1, 0, 0,
                new Roll().setTicksUntilRoll(Game.second));
    }
}
