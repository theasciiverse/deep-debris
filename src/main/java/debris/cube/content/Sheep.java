package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Sheep extends Cube {
    public Sheep() {
        super("sheep", "ӧ", 1F, 3F, CubeCategory.TERRAIN, (byte)5, 10, 0, 0, 3, 0, 1, new ArrayList<>(List.of(
                new Shearable().setReward(5).addComplementReturnThis(new SheepAnimation()),
                new Regen().setRegen(1),
                new Lurking().setTicksUntilMove((short)(Game.second*10)),
                new Weight().setHover((short)0)
        )));
        factions.add(1);
    }
}
