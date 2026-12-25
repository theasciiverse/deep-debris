package debris.cube.content;

import debris.Game;
import debris.cube.Cube;
import debris.cube.CubeCategory;
import debris.cube.ability.*;

import java.util.ArrayList;
import java.util.List;

public class Reaper extends Cube {
    public Reaper() {
        super("reaper", "ʧ", 21F, 21F, CubeCategory.VOLATILE, (byte)-22, 30, 15, 0, 10, 0, 4, new ArrayList<>(List.of(
                new Melee().setDamage(33).setTicksUntilDamage((short)(Game.second*5)),
                new Leach().setLeach(2),
                new Weight().setHover((short)2),
                new Armour(),
                new DanceDeath()
        )));
        factions.add(1);
    }
}
